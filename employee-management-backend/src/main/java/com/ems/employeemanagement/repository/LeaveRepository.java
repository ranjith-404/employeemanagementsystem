package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.Leave;
import com.ems.employeemanagement.entity.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    // Leave history for one employee
    Page<Leave> findByEmployee_EmployeeId(Long employeeId, Pageable pageable);

    // Admin dashboard: all pending leave requests awaiting approval
    List<Leave> findByStatus(LeaveStatus status);

    Page<Leave> findByStatus(LeaveStatus status, Pageable pageable);
}