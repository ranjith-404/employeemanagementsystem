package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.Payslip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, Long> {

    // Payslip history for one employee, paginated
    Page<Payslip> findByEmployee_EmployeeId(Long employeeId, Pageable pageable);

    // Prevents generating two payslips for the same employee/month/year
    Optional<Payslip> findByEmployee_EmployeeIdAndMonthAndYear(
            Long employeeId, Integer month, Integer year);

    // Payroll report: everyone's payslips for a given month/year
    List<Payslip> findByMonthAndYear(Integer month, Integer year);
}