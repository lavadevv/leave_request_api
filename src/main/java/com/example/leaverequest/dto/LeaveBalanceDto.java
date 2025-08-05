package com.example.leaverequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceDto {
    
    private Long id;
    private Long userId;
    
    private Integer annualLeaveTotal;
    private Integer annualLeaveUsed;
    private Integer annualLeaveRemaining;
    
    private Integer sickLeaveTotal;
    private Integer sickLeaveUsed;
    private Integer sickLeaveRemaining;
    
    private Integer otherLeaveTotal;
    private Integer otherLeaveUsed;
    private Integer otherLeaveRemaining;
    
    private Integer year;
}
