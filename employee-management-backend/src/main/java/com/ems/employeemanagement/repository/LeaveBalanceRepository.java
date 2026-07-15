package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.LeaveBalance;
import com.ems.employeemanagement.entity.enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByEmployee_EmployeeIdAndLeaveTypeAndYear(
            Long employeeId, LeaveType leaveType, Integer year);

    List<LeaveBalance> findByEmployee_EmployeeIdAndYear(Long employeeId, Integer year);
}