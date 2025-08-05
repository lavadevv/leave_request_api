package com.example.leaverequest.model;

public enum LeaveStatus {
    PENDING("Đang chờ"),
    APPROVED("Đã duyệt"),
    REJECTED("Từ chối");
    
    private final String description;
    
    LeaveStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
