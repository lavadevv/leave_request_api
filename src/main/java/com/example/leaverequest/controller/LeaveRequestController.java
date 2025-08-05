package com.example.leaverequest.controller;

import com.example.leaverequest.dto.ApproveRejectRequestDto;
import com.example.leaverequest.dto.CreateLeaveRequestDto;
import com.example.leaverequest.dto.LeaveRequestDto;
import com.example.leaverequest.dto.LeaveStatisticsDto;
import com.example.leaverequest.service.LeaveRequestService;
import com.example.leaverequest.service.LeaveStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final LeaveStatisticsService leaveStatisticsService;

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<LeaveRequestDto> createLeaveRequest(
            Authentication authentication,
            @Valid @RequestBody CreateLeaveRequestDto createLeaveRequestDto) {
        LeaveRequestDto leaveRequestDto = leaveRequestService.createLeaveRequest(
                authentication.getName(), createLeaveRequestDto);
        return ResponseEntity.ok(leaveRequestDto);
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<List<LeaveRequestDto>> getMyLeaveRequests(Authentication authentication) {
        List<LeaveRequestDto> leaveRequests = leaveRequestService.getLeaveRequestsByEmployee(authentication.getName());
        return ResponseEntity.ok(leaveRequests);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<List<LeaveRequestDto>> getPendingLeaveRequests() {
        List<LeaveRequestDto> pendingRequests = leaveRequestService.getPendingLeaveRequests();
        return ResponseEntity.ok(pendingRequests);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'MANAGER')")
    public ResponseEntity<LeaveRequestDto> getLeaveRequestById(@PathVariable Long id) {
        LeaveRequestDto leaveRequest = leaveRequestService.getLeaveRequestById(id);
        return ResponseEntity.ok(leaveRequest);
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<LeaveRequestDto> approveOrRejectLeaveRequest(
            @PathVariable Long id,
            @Valid @RequestBody ApproveRejectRequestDto approveRejectRequestDto) {
        LeaveRequestDto leaveRequest = leaveRequestService.approveOrRejectLeaveRequest(id, approveRejectRequestDto);
        return ResponseEntity.ok(leaveRequest);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<LeaveStatisticsDto> getLeaveStatistics(Authentication authentication) {
        LeaveStatisticsDto statistics = leaveStatisticsService.getLeaveStatistics(authentication.getName());
        return ResponseEntity.ok(statistics);
    }
    
    @GetMapping("/department-statistics")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getDepartmentLeaveStatistics(Authentication authentication) {
        Map<String, Object> statistics = leaveStatisticsService.getDepartmentLeaveStatistics(authentication.getName());
        return ResponseEntity.ok(statistics);
    }
}
