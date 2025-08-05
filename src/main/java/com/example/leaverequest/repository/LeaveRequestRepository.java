package com.example.leaverequest.repository;

import com.example.leaverequest.model.LeaveRequest;
import com.example.leaverequest.model.LeaveStatus;
import com.example.leaverequest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployee(User employee);
    List<LeaveRequest> findByStatus(LeaveStatus status);
    Optional<LeaveRequest> findByProcessInstanceId(String processInstanceId);
    
    // Find active leave requests for a user
    List<LeaveRequest> findByEmployeeAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            User employee, LeaveStatus status, LocalDate currentDate, LocalDate currentDate2);
}
