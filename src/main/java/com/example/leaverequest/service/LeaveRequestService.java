package com.example.leaverequest.service;

import com.example.leaverequest.dto.ApproveRejectRequestDto;
import com.example.leaverequest.dto.CreateLeaveRequestDto;
import com.example.leaverequest.dto.LeaveRequestDto;
import com.example.leaverequest.model.LeaveBalance;
import com.example.leaverequest.model.LeaveRequest;
import com.example.leaverequest.model.LeaveStatus;
import com.example.leaverequest.model.LeaveType;
import com.example.leaverequest.model.User;
import com.example.leaverequest.repository.LeaveBalanceRepository;
import com.example.leaverequest.repository.LeaveRequestRepository;
import com.example.leaverequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final NotificationService notificationService;

    @Transactional
    public LeaveRequestDto createLeaveRequest(String username, CreateLeaveRequestDto createLeaveRequestDto) {
        // Lấy thông tin người dùng
        User employee = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + username));

        // Tính toán số ngày nghỉ
        long days = ChronoUnit.DAYS.between(createLeaveRequestDto.getStartDate(), createLeaveRequestDto.getEndDate()) + 1;
        
        // Tạo yêu cầu nghỉ phép
        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(employee)
                .leaveType(createLeaveRequestDto.getLeaveType())
                .startDate(createLeaveRequestDto.getStartDate())
                .endDate(createLeaveRequestDto.getEndDate())
                .totalDays((int) days)
                .reason(createLeaveRequestDto.getReason())
                .status(LeaveStatus.PENDING)
                .requestDate(LocalDate.now())
                .build();

        // Lưu vào database
        leaveRequest = leaveRequestRepository.save(leaveRequest);
        
        // Khởi động quy trình Camunda
        Map<String, Object> variables = new HashMap<>();
        variables.put("requestId", leaveRequest.getId());
        variables.put("employeeName", employee.getFullName());
        variables.put("leaveType", leaveRequest.getLeaveType().getDescription());
        variables.put("startDate", leaveRequest.getStartDate().toString());
        variables.put("endDate", leaveRequest.getEndDate().toString());
        variables.put("totalDays", leaveRequest.getTotalDays());
        variables.put("reason", leaveRequest.getReason());
        
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("leave-request-process", variables);
        
        // Cập nhật process instance ID vào đơn nghỉ phép
        leaveRequest.setProcessInstanceId(processInstance.getProcessInstanceId());
        leaveRequestRepository.save(leaveRequest);
        
        // Gửi thông báo cho quản lý
        notificationService.sendNewLeaveRequestNotification(leaveRequest);
        
        log.info("Created leave request with ID: {} and started process instance: {}", 
                leaveRequest.getId(), processInstance.getProcessInstanceId());
                
        return mapToDto(leaveRequest);
    }
    
    @Transactional
    public LeaveRequestDto approveOrRejectLeaveRequest(Long requestId, ApproveRejectRequestDto approveRejectRequestDto) {
        // Lấy thông tin yêu cầu nghỉ phép
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu nghỉ phép với ID: " + requestId));
        
        // Cập nhật nhận xét của quản lý
        leaveRequest.setManagerComments(approveRejectRequestDto.getComments());
        
        // Lấy task từ Camunda
        Task task = taskService.createTaskQuery()
                .processInstanceId(leaveRequest.getProcessInstanceId())
                .singleResult();
        
        if (task == null) {
            throw new RuntimeException("Không tìm thấy task cho yêu cầu nghỉ phép này");
        }
        
        // Hoàn thành task với biến approved
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", approveRejectRequestDto.isApproved());
        taskService.complete(task.getId(), variables);
        
        // If approved, update the leave balance
        if (approveRejectRequestDto.isApproved()) {
            updateLeaveBalance(leaveRequest);
        }
        
        log.info("Leave request {} has been {} by manager", 
                requestId, approveRejectRequestDto.isApproved() ? "approved" : "rejected");
        
        // Trả về DTO (trạng thái sẽ được cập nhật bởi các delegate handlers)
        return mapToDto(leaveRequest);
    }
    
    /**
     * Update the leave balance when a leave request is approved
     * @param leaveRequest The approved leave request
     */
    private void updateLeaveBalance(LeaveRequest leaveRequest) {
        User employee = leaveRequest.getEmployee();
        int currentYear = LocalDate.now().getYear();
        
        // Get or create leave balance for the current year
        LeaveBalance leaveBalance = leaveBalanceRepository.findByUserAndYear(employee, currentYear)
                .orElse(LeaveBalance.builder()
                        .user(employee)
                        .annualLeaveTotal(15)
                        .annualLeaveUsed(0)
                        .sickLeaveTotal(10)
                        .sickLeaveUsed(0)
                        .otherLeaveTotal(5)
                        .otherLeaveUsed(0)
                        .year(currentYear)
                        .build());
        
        // Update the used leave based on leave type
        LeaveType leaveType = leaveRequest.getLeaveType();
        int daysUsed = leaveRequest.getTotalDays();
        
        switch (leaveType) {
            case ANNUAL_LEAVE:
                leaveBalance.setAnnualLeaveUsed(leaveBalance.getAnnualLeaveUsed() + daysUsed);
                break;
            case SICK_LEAVE:
                leaveBalance.setSickLeaveUsed(leaveBalance.getSickLeaveUsed() + daysUsed);
                break;
            default:
                leaveBalance.setOtherLeaveUsed(leaveBalance.getOtherLeaveUsed() + daysUsed);
                break;
        }
        
        // Save the updated balance
        leaveBalanceRepository.save(leaveBalance);
        log.info("Updated leave balance for user {} for {} days of {}", 
                employee.getUsername(), daysUsed, leaveType);
    }
    
    public List<LeaveRequestDto> getLeaveRequestsByEmployee(String username) {
        User employee = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + username));
                
        return leaveRequestRepository.findByEmployee(employee).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<LeaveRequestDto> getPendingLeaveRequests() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public LeaveRequestDto getLeaveRequestById(Long id) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu nghỉ phép với ID: " + id));
                
        return mapToDto(leaveRequest);
    }
    
    private LeaveRequestDto mapToDto(LeaveRequest leaveRequest) {
        return LeaveRequestDto.builder()
                .id(leaveRequest.getId())
                .employeeId(leaveRequest.getEmployee().getId())
                .employeeName(leaveRequest.getEmployee().getFullName())
                .leaveType(leaveRequest.getLeaveType())
                .startDate(leaveRequest.getStartDate())
                .endDate(leaveRequest.getEndDate())
                .totalDays(leaveRequest.getTotalDays())
                .reason(leaveRequest.getReason())
                .status(leaveRequest.getStatus().getDescription())
                .managerComments(leaveRequest.getManagerComments())
                .createdAt(leaveRequest.getRequestDate())
                .build();
    }
}
