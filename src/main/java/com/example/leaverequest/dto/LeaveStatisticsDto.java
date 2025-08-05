package com.example.leaverequest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveStatisticsDto {
    
    private LeaveBalanceDto leaveBalance;
    private RequestStatsDto requestStats;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestStatsDto {
        private Integer pending;
        private Integer approved;
        private Integer rejected;
    }
}
