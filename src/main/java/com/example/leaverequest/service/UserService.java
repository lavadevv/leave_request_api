package com.example.leaverequest.service;

import com.example.leaverequest.dto.UserDto;
import com.example.leaverequest.dto.UserWithStatusDto;
import com.example.leaverequest.model.EmployeeStatus;
import com.example.leaverequest.model.LeaveRequest;
import com.example.leaverequest.model.LeaveStatus;
import com.example.leaverequest.model.User;
import com.example.leaverequest.repository.LeaveRequestRepository;
import com.example.leaverequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
    }

    public List<UserWithStatusDto> getUsersWithStatus() {
        List<User> users = userRepository.findAll();
        List<UserWithStatusDto> result = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        
        for (User user : users) {
            // Find active leave requests for this user
            List<LeaveRequest> activeLeaveRequests = leaveRequestRepository.findByEmployeeAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    user, LeaveStatus.APPROVED, today, today);
            
            UserWithStatusDto.UserWithStatusDtoBuilder builder = UserWithStatusDto.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .department(user.getDepartment());
            
            if (!activeLeaveRequests.isEmpty()) {
                // User is currently on leave
                LeaveRequest activeLeave = activeLeaveRequests.get(0);
                builder.status(EmployeeStatus.ON_LEAVE)
                        .leaveType(activeLeave.getLeaveType())
                        .leaveStartDate(activeLeave.getStartDate())
                        .leaveEndDate(activeLeave.getEndDate())
                        .leaveReason(activeLeave.getReason());
            } else {
                // User is working
                builder.status(EmployeeStatus.WORKING);
            }
            
            result.add(builder.build());
        }
        
        return result;
    }
    
    private UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .department(user.getDepartment())
                .build();
    }
}
