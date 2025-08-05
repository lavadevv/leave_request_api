package com.example.leaverequest.service;

import com.example.leaverequest.dto.LeaveBalanceDto;
import com.example.leaverequest.dto.LeaveStatisticsDto;
import com.example.leaverequest.model.LeaveBalance;
import com.example.leaverequest.model.LeaveRequest;
import com.example.leaverequest.model.LeaveStatus;
import com.example.leaverequest.model.Role;
import com.example.leaverequest.model.User;
import com.example.leaverequest.repository.LeaveBalanceRepository;
import com.example.leaverequest.repository.LeaveRequestRepository;
import com.example.leaverequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveStatisticsService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;

    /**
     * Get leave statistics for a specific user
     * @param username The username of the employee
     * @return LeaveStatisticsDto containing leave balance and request statistics
     */
    public LeaveStatisticsDto getLeaveStatistics(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        // Get the current year
        int currentYear = LocalDate.now().getYear();
        
        // Get leave balance for the current year
        LeaveBalance leaveBalance = leaveBalanceRepository.findByUserAndYear(user, currentYear)
                .orElse(createDefaultLeaveBalance(user, currentYear));
        
        // Convert to DTO
        LeaveBalanceDto leaveBalanceDto = convertToLeaveBalanceDto(leaveBalance);
        
        // Get request statistics
        List<LeaveRequest> userRequests = leaveRequestRepository.findByEmployee(user);
        
        LeaveStatisticsDto.RequestStatsDto requestStats = LeaveStatisticsDto.RequestStatsDto.builder()
                .pending((int) userRequests.stream().filter(req -> req.getStatus() == LeaveStatus.PENDING).count())
                .approved((int) userRequests.stream().filter(req -> req.getStatus() == LeaveStatus.APPROVED).count())
                .rejected((int) userRequests.stream().filter(req -> req.getStatus() == LeaveStatus.REJECTED).count())
                .build();
        
        return LeaveStatisticsDto.builder()
                .leaveBalance(leaveBalanceDto)
                .requestStats(requestStats)
                .build();
    }
    
    /**
     * Get department leave statistics for a manager
     * @param username The username of the manager
     * @return Map containing various statistics for the department
     */
    public Map<String, Object> getDepartmentLeaveStatistics(String username) {
        User manager = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        // Get all employees in the department (for simplicity, all users who aren't managers or admins)
        List<User> departmentEmployees = userRepository.findAll().stream()
                .filter(user -> user.getRole() != Role.MANAGER && user.getRole() != Role.ADMIN)
                .collect(Collectors.toList());
        
        // Get all leave requests for the department
        List<LeaveRequest> departmentRequests = new ArrayList<>();
        for (User employee : departmentEmployees) {
            departmentRequests.addAll(leaveRequestRepository.findByEmployee(employee));
        }
        
        // Calculate employees currently on leave
        LocalDate today = LocalDate.now();
        long onLeaveCount = departmentEmployees.stream()
                .filter(employee -> isEmployeeOnLeave(employee, today))
                .count();
        
        // Calculate upcoming leaves (next 30 days)
        LocalDate thirtyDaysLater = today.plusDays(30);
        long upcomingLeaves = departmentRequests.stream()
                .filter(request -> request.getStatus() == LeaveStatus.APPROVED)
                .filter(request -> request.getStartDate().isAfter(today) && !request.getStartDate().isAfter(thirtyDaysLater))
                .count();
        
        // Calculate leave type distribution
        Map<String, Integer> leaveTypeDistribution = new HashMap<>();
        departmentRequests.forEach(request -> {
            String leaveType = request.getLeaveType().toString();
            leaveTypeDistribution.put(leaveType, leaveTypeDistribution.getOrDefault(leaveType, 0) + 1);
        });
        
        // Determine the maximum count for scaling the chart
        int maxTypeCount = leaveTypeDistribution.isEmpty() ? 0 : 
                Collections.max(leaveTypeDistribution.values());
        
        // Build the statistics response
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalRequests", departmentRequests.size());
        statistics.put("pendingRequests", departmentRequests.stream()
                .filter(request -> request.getStatus() == LeaveStatus.PENDING)
                .count());
        statistics.put("onLeaveCount", onLeaveCount);
        statistics.put("upcomingLeaves", upcomingLeaves);
        statistics.put("leaveTypeDistribution", leaveTypeDistribution);
        statistics.put("maxTypeCount", maxTypeCount);
        
        return statistics;
    }
    
    /**
     * Check if an employee is currently on leave
     * @param employee The employee to check
     * @param date The date to check against
     * @return true if the employee is on leave on the given date
     */
    private boolean isEmployeeOnLeave(User employee, LocalDate date) {
        return leaveRequestRepository.findByEmployee(employee).stream()
                .anyMatch(request -> 
                    request.getStatus() == LeaveStatus.APPROVED && 
                    !date.isBefore(request.getStartDate()) && 
                    !date.isAfter(request.getEndDate())
                );
    }
    
    /**
     * Create a default leave balance for a new user or a new year
     * @param user The user to create the balance for
     * @param year The year for the balance
     * @return A new LeaveBalance entity
     */
    private LeaveBalance createDefaultLeaveBalance(User user, int year) {
        LeaveBalance newBalance = LeaveBalance.builder()
                .user(user)
                .annualLeaveTotal(15) // Default values
                .annualLeaveUsed(0)
                .sickLeaveTotal(10)
                .sickLeaveUsed(0)
                .otherLeaveTotal(5)
                .otherLeaveUsed(0)
                .year(year)
                .build();
        
        return leaveBalanceRepository.save(newBalance);
    }
    
    /**
     * Convert LeaveBalance entity to DTO
     * @param leaveBalance The entity to convert
     * @return LeaveBalanceDto
     */
    private LeaveBalanceDto convertToLeaveBalanceDto(LeaveBalance leaveBalance) {
        return LeaveBalanceDto.builder()
                .id(leaveBalance.getId())
                .userId(leaveBalance.getUser().getId())
                .annualLeaveTotal(leaveBalance.getAnnualLeaveTotal())
                .annualLeaveUsed(leaveBalance.getAnnualLeaveUsed())
                .annualLeaveRemaining(leaveBalance.getAnnualLeaveRemaining())
                .sickLeaveTotal(leaveBalance.getSickLeaveTotal())
                .sickLeaveUsed(leaveBalance.getSickLeaveUsed())
                .sickLeaveRemaining(leaveBalance.getSickLeaveRemaining())
                .otherLeaveTotal(leaveBalance.getOtherLeaveTotal())
                .otherLeaveUsed(leaveBalance.getOtherLeaveUsed())
                .otherLeaveRemaining(leaveBalance.getOtherLeaveRemaining())
                .year(leaveBalance.getYear())
                .build();
    }
}
