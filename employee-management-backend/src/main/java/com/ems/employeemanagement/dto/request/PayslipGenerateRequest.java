package com.ems.employeemanagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PayslipGenerateRequest {

    @NotNull(message = "Employee is required")
    private Long employeeId;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    @NotNull(message = "Year is required")
    private Integer year;

    @PositiveOrZero(message = "Bonus cannot be negative")
    private BigDecimal bonus;

    @PositiveOrZero(message = "Deductions cannot be negative")
    private BigDecimal deductions;
}