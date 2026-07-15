package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.request.SalaryDetailsRequest;
import com.ems.employeemanagement.dto.response.SalaryDetailsResponse;
import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.SalaryDetails;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.EmployeeRepository;
import com.ems.employeemanagement.repository.SalaryDetailsRepository;
import com.ems.employeemanagement.service.SalaryDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SalaryDetailsServiceImpl implements SalaryDetailsService {

    private final SalaryDetailsRepository salaryDetailsRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional
    public SalaryDetailsResponse setSalaryDetails(SalaryDetailsRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        // Upsert: update existing record if present, otherwise create a new one.
        // This keeps SalaryDetails as a true "current state" table (one row per employee)
        SalaryDetails details = salaryDetailsRepository.findByEmployee_EmployeeId(request.getEmployeeId())
                .orElse(SalaryDetails.builder().employee(employee).build());

        details.setBasicSalary(request.getBasicSalary());
        details.setHra(request.getHra() != null ? request.getHra() : BigDecimal.ZERO);
        details.setDa(request.getDa() != null ? request.getDa() : BigDecimal.ZERO);
        details.setOtherAllowances(request.getOtherAllowances() != null ? request.getOtherAllowances() : BigDecimal.ZERO);
        details.setEffectiveDate(request.getEffectiveDate());

        return toResponse(salaryDetailsRepository.save(details));
    }

    @Override
    @Transactional(readOnly = true)
    public SalaryDetailsResponse getSalaryDetails(Long employeeId) {
        SalaryDetails details = salaryDetailsRepository.findByEmployee_EmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salary details not found for employee id: " + employeeId));
        return toResponse(details);
    }

    private SalaryDetailsResponse toResponse(SalaryDetails d) {
        BigDecimal gross = d.getBasicSalary()
                .add(d.getHra())
                .add(d.getDa())
                .add(d.getOtherAllowances());

        return SalaryDetailsResponse.builder()
                .employeeId(d.getEmployee().getEmployeeId())
                .employeeName(d.getEmployee().getFirstName() + " " + d.getEmployee().getLastName())
                .basicSalary(d.getBasicSalary())
                .hra(d.getHra())
                .da(d.getDa())
                .otherAllowances(d.getOtherAllowances())
                .grossMonthly(gross)
                .effectiveDate(d.getEffectiveDate())
                .build();
    }
}