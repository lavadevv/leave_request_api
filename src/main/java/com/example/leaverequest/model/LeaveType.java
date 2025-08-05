package com.example.leaverequest.model;

public enum LeaveType {
    ANNUAL_LEAVE("Nghỉ phép thường niên"),
    SICK_LEAVE("Nghỉ ốm"),
    MATERNITY_LEAVE("Nghỉ thai sản"),
    UNPAID_LEAVE("Nghỉ không lương"),
    EMERGENCY_LEAVE("Nghỉ khẩn cấp");
    
    private final String description;
    
    LeaveType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
