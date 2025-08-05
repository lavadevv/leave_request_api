package com.example.leaverequest.config;

import com.example.leaverequest.model.LeaveBalance;
import com.example.leaverequest.model.User;
import com.example.leaverequest.repository.LeaveBalanceRepository;
import com.example.leaverequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class LeaveBalanceDataSeeder {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    @Bean
    public CommandLineRunner seedLeaveBalances() {
        return args -> {
            // Check if leave balances already exist
            if (leaveBalanceRepository.count() > 0) {
                log.info("Leave balances already seeded");
                return;
            }

            // Get all users
            List<User> users = userRepository.findAll();
            int currentYear = LocalDate.now().getYear();

            // Create default leave balances for each user
            for (User user : users) {
                LeaveBalance leaveBalance = LeaveBalance.builder()
                        .user(user)
                        .annualLeaveTotal(15)
                        .annualLeaveUsed(0)
                        .sickLeaveTotal(10)
                        .sickLeaveUsed(0)
                        .otherLeaveTotal(5)
                        .otherLeaveUsed(0)
                        .year(currentYear)
                        .build();
                
                leaveBalanceRepository.save(leaveBalance);
            }
            
            log.info("Leave balances seeded for {} users", users.size());
        };
    }
}
