package com.example.leaverequest.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "leave_balance")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "annual_leave_total")
    private Integer annualLeaveTotal;
    
    @Column(name = "annual_leave_used")
    private Integer annualLeaveUsed;
    
    @Column(name = "sick_leave_total")
    private Integer sickLeaveTotal;
    
    @Column(name = "sick_leave_used")
    private Integer sickLeaveUsed;
    
    @Column(name = "other_leave_total")
    private Integer otherLeaveTotal;
    
    @Column(name = "other_leave_used")
    private Integer otherLeaveUsed;
    
    @Column(name = "year")
    private Integer year;
    
    public Integer getAnnualLeaveRemaining() {
        return annualLeaveTotal - annualLeaveUsed;
    }
    
    public Integer getSickLeaveRemaining() {
        return sickLeaveTotal - sickLeaveUsed;
    }
    
    public Integer getOtherLeaveRemaining() {
        return otherLeaveTotal - otherLeaveUsed;
    }
}
