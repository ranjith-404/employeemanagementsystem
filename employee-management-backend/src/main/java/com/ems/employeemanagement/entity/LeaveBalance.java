package com.ems.employeemanagement.entity;

import com.ems.employeemanagement.entity.enums.LeaveType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "leave_balance", uniqueConstraints = {
        @UniqueConstraint(name = "uq_employee_leavetype_year",
                columnNames = {"employee_id", "leave_type", "year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leave_balance_id")
    private Long leaveBalanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    private LeaveType leaveType;

    @Column(name = "total_leaves", nullable = false)
    @Builder.Default
    private Integer totalLeaves = 0;

    @Column(name = "used_leaves", nullable = false)
    @Builder.Default
    private Integer usedLeaves = 0;

    // Generated column — Hibernate reads it but never writes to it
    @Column(name = "remaining_leaves", insertable = false, updatable = false)
    private Integer remainingLeaves;

    @Column(name = "year", nullable = false)
    private Integer year;
}