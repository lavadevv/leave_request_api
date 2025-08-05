package com.example.leaverequest.service;

import com.example.leaverequest.model.LeaveRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    public void sendLeaveRequestApprovedNotification(LeaveRequest leaveRequest) {
        log.info("Gửi thông báo phê duyệt cho nhân viên: {}", leaveRequest.getEmployee().getUsername());
        // Trong môi trường thực tế, ở đây có thể gửi email, SMS, hoặc thông báo trong hệ thống
    }

    public void sendLeaveRequestRejectedNotification(LeaveRequest leaveRequest) {
        log.info("Gửi thông báo từ chối cho nhân viên: {}", leaveRequest.getEmployee().getUsername());
        // Trong môi trường thực tế, ở đây có thể gửi email, SMS, hoặc thông báo trong hệ thống
    }
    
    public void sendNewLeaveRequestNotification(LeaveRequest leaveRequest) {
        log.info("Gửi thông báo yêu cầu mới cho quản lý");
        // Trong môi trường thực tế, ở đây có thể gửi email, SMS, hoặc thông báo trong hệ thống cho quản lý
    }
}
