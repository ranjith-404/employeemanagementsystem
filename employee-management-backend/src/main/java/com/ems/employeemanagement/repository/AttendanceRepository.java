package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Used to check "has this employee already checked in today?"
    Optional<Attendance> findByEmployee_EmployeeIdAndAttDate(Long employeeId, LocalDate attDate);

    // Attendance history for one employee, paginated
    Page<Attendance> findByEmployee_EmployeeId(Long employeeId, Pageable pageable);

    // Monthly attendance: all records for an employee within a date range
    List<Attendance> findByEmployee_EmployeeIdAndAttDateBetween(
            Long employeeId, LocalDate startDate, LocalDate endDate);

    // Used by dashboard "Attendance Summary" card — today's attendance across all employees
    List<Attendance> findByAttDate(LocalDate attDate);
}