package com.ems.employeemanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class SalaryDetailsRequest {

    @NotNull(message = "Employee is required")
    private Long employeeId;

    @NotNull(message = "Basic salary is required")
    @Positive(message = "Basic salary must be positive")
    private BigDecimal basicSalary;

    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal otherAllowances;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;
}