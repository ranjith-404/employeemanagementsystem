package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.SalaryDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SalaryDetailsRepository extends JpaRepository<SalaryDetails, Long> {

    Optional<SalaryDetails> findByEmployee_EmployeeId(Long employeeId);

    boolean existsByEmployee_EmployeeId(Long employeeId);
}