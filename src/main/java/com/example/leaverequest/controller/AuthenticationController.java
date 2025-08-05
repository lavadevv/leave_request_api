package com.example.leaverequest.controller;

import com.example.leaverequest.dto.LoginRequest;
import com.example.leaverequest.dto.LoginResponse;
import com.example.leaverequest.model.User;
import com.example.leaverequest.model.Role;
import com.example.leaverequest.repository.UserRepository;
import com.example.leaverequest.security.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        // Tạo tài khoản mẫu nếu chưa có
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin"))
                    .fullName("Admin User")
                    .email("admin@example.com")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }
        
        if (!userRepository.existsByUsername("manager")) {
            User manager = User.builder()
                    .username("manager")
                    .password(passwordEncoder.encode("manager"))
                    .fullName("Manager User")
                    .email("manager@example.com")
                    .department("IT Department")
                    .role(Role.MANAGER)
                    .build();
            userRepository.save(manager);
        }
        
        if (!userRepository.existsByUsername("employee")) {
            User employee = User.builder()
                    .username("employee")
                    .password(passwordEncoder.encode("employee"))
                    .fullName("Employee User")
                    .email("employee@example.com")
                    .department("IT Department")
                    .role(Role.EMPLOYEE)
                    .build();
            userRepository.save(employee);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        log.info("Login attempt with username: {}", loginRequest.getUsername());
        
        try {
            // Authenticate with username/email and password
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            
            log.info("Authentication successful for: {}", loginRequest.getUsername());
            
            // Load user details
            final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
            final String token = jwtTokenUtil.generateToken(userDetails);
            
            // Find user by username or email
            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseGet(() -> userRepository.findByEmail(loginRequest.getUsername())
                            .orElseThrow(() -> new BadCredentialsException("Tên đăng nhập hoặc mật khẩu không đúng")));
            
            log.info("Login successful for user: {}, role: {}", user.getUsername(), user.getRole());
            
            return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), user.getRole().name()));
        } catch (BadCredentialsException e) {
            log.warn("Login failed for username: {}", loginRequest.getUsername());
            return ResponseEntity.badRequest().body("Tên đăng nhập hoặc mật khẩu không đúng");
        } catch (Exception e) {
            log.error("Error during login for username: {}", loginRequest.getUsername(), e);
            return ResponseEntity.badRequest().body("Đã xảy ra lỗi trong quá trình đăng nhập");
        }
    }
}
