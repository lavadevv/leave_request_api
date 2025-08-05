package com.example.leaverequest.service;

import com.example.leaverequest.model.LeaveRequest;
import com.example.leaverequest.model.LeaveStatus;
import com.example.leaverequest.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LeaveRequestApprovedHandler implements JavaDelegate {

    private final LeaveRequestRepository leaveRequestRepository;
    private final NotificationService notificationService;

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String processInstanceId = execution.getProcessInstanceId();
        log.info("Processing approved leave request for process instance: {}", processInstanceId);
        
        // Lấy thông tin yêu cầu nghỉ phép từ database
        LeaveRequest leaveRequest = leaveRequestRepository.findByProcessInstanceId(processInstanceId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu nghỉ phép với ID: " + processInstanceId));
        
        // Cập nhật trạng thái thành APPROVED
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequestRepository.save(leaveRequest);
        
        // Gửi thông báo cho nhân viên
        notificationService.sendLeaveRequestApprovedNotification(leaveRequest);
        
        log.info("Leave request has been approved successfully: {}", leaveRequest.getId());
    }
}
