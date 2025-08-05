package com.example.leaverequest.config;

import com.example.leaverequest.model.User;
import com.example.leaverequest.model.Role;
import com.example.leaverequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
    }

    private void seedUsers() {
        // Tạo tài khoản mẫu nếu chưa có
        if (userRepository.count() == 0) {
            log.info("Seeding users...");
            
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin"))
                    .fullName("Admin User")
                    .email("admin@example.com")
                    .department("Administration")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            
            User manager = User.builder()
                    .username("manager")
                    .password(passwordEncoder.encode("manager"))
                    .fullName("Manager User")
                    .email("manager@example.com")
                    .department("IT Department")
                    .role(Role.MANAGER)
                    .build();
            userRepository.save(manager);
            
            User employee = User.builder()
                    .username("employee")
                    .password(passwordEncoder.encode("employee"))
                    .fullName("Employee User")
                    .email("employee@example.com")
                    .department("IT Department")
                    .role(Role.EMPLOYEE)
                    .build();
            userRepository.save(employee);
            
            User employee2 = User.builder()
                    .username("employee2")
                    .password(passwordEncoder.encode("employee2"))
                    .fullName("Jane Smith")
                    .email("jane.smith@example.com")
                    .department("Marketing")
                    .role(Role.EMPLOYEE)
                    .build();
            userRepository.save(employee2);
            
            User employee3 = User.builder()
                    .username("employee3")
                    .password(passwordEncoder.encode("employee3"))
                    .fullName("Mark Johnson")
                    .email("mark.johnson@example.com")
                    .department("Finance")
                    .role(Role.EMPLOYEE)
                    .build();
            userRepository.save(employee3);
            
            log.info("Users seeded successfully");
        }
    }
}
