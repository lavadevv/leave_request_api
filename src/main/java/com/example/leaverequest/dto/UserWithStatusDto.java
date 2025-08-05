package com.example.leaverequest.dto;

import com.example.leaverequest.model.EmployeeStatus;
import com.example.leaverequest.model.LeaveType;
import com.example.leaverequest.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserWithStatusDto {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private Role role;
    private String department;
    private EmployeeStatus status;
    
    // Fields for employees on leave
    private LeaveType leaveType;
    private LocalDate leaveStartDate;
    private LocalDate leaveEndDate;
    private String leaveReason;
}
