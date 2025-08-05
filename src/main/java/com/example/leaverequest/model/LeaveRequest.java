package com.example.leaverequest.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Enumerated(EnumType.STRING)
    private LeaveType leaveType;

    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
    private String reason;

    @Enumerated(EnumType.STRING)
    private LeaveStatus status;

    private String processInstanceId;
    
    private String managerComments;
    
    private LocalDate requestDate;
    
    @PrePersist
    public void prePersist() {
        requestDate = LocalDate.now();
        status = LeaveStatus.PENDING;
    }
}
