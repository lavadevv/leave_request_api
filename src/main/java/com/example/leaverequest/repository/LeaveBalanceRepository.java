package com.example.leaverequest.repository;

import com.example.leaverequest.model.LeaveBalance;
import com.example.leaverequest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    
    Optional<LeaveBalance> findByUserAndYear(User user, Integer year);
    
}
