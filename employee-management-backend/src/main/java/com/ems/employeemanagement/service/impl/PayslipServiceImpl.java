package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.request.PayslipGenerateRequest;
import com.ems.employeemanagement.dto.response.PayslipResponse;
import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.Payslip;
import com.ems.employeemanagement.entity.SalaryDetails;
import com.ems.employeemanagement.entity.enums.PayslipStatus;
import com.ems.employeemanagement.exception.BusinessRuleException;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.EmployeeRepository;
import com.ems.employeemanagement.repository.PayslipRepository;
import com.ems.employeemanagement.repository.SalaryDetailsRepository;
import com.ems.employeemanagement.service.PayslipService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PayslipServiceImpl implements PayslipService {

    private final PayslipRepository payslipRepository;
    private final SalaryDetailsRepository salaryDetailsRepository;
    private final EmployeeRepository employeeRepository;

    // Simplified flat-rate tax rule for learning purposes:
    // no tax below this monthly gross, flat percentage above it.
    // A real payroll system would use progressive government tax slabs instead.
    private static final BigDecimal TAX_FREE_THRESHOLD = new BigDecimal("50000");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10"); // 10%

    @Override
    @Transactional
    public PayslipResponse generatePayslip(PayslipGenerateRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        // Business rule: one payslip per employee per month — backed by the
        // uq_employee_month_year constraint at the database level too (Step 2)
        payslipRepository.findByEmployee_EmployeeIdAndMonthAndYear(
                        request.getEmployeeId(), request.getMonth(), request.getYear())
                .ifPresent(p -> {
                    throw new BusinessRuleException(
                            "Payslip already generated for employee " + request.getEmployeeId() +
                                    " for " + request.getMonth() + "/" + request.getYear());
                });

        SalaryDetails salary = salaryDetailsRepository.findByEmployee_EmployeeId(request.getEmployeeId())
                .orElseThrow(() -> new BusinessRuleException(
                        "Cannot generate payslip — no salary details configured for this employee"));

        BigDecimal bonus = request.getBonus() != null ? request.getBonus() : BigDecimal.ZERO;
        BigDecimal deductions = request.getDeductions() != null ? request.getDeductions() : BigDecimal.ZERO;

        BigDecimal allowances = salary.getHra().add(salary.getDa()).add(salary.getOtherAllowances());
        BigDecimal grossPay = salary.getBasicSalary().add(allowances).add(bonus);

        BigDecimal tax = calculateTax(grossPay);

        BigDecimal netSalary = grossPay.subtract(deductions).subtract(tax);

        Payslip payslip = Payslip.builder()
                .employee(employee)
                .month(request.getMonth())
                .year(request.getYear())
                .basicSalary(salary.getBasicSalary())
                .allowances(allowances)
                .bonus(bonus)
                .deductions(deductions)
                .tax(tax)
                .netSalary(netSalary)
                .status(PayslipStatus.GENERATED)
                .build();

        return toResponse(payslipRepository.save(payslip));
    }

    // Flat-rate calculation, rounded to 2 decimal places using HALF_UP
    // (standard rounding for currency — 0.005 rounds up to 0.01, never truncated silently)
    private BigDecimal calculateTax(BigDecimal grossPay) {
        if (grossPay.compareTo(TAX_FREE_THRESHOLD) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal taxableAmount = grossPay.subtract(TAX_FREE_THRESHOLD);
        return taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PayslipResponse> getPayslipHistory(Long employeeId, Pageable pageable) {
        return payslipRepository.findByEmployee_EmployeeId(employeeId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PayslipResponse getPayslipById(Long payslipId) {
        Payslip payslip = payslipRepository.findById(payslipId)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found with id: " + payslipId));
        return toResponse(payslip);
    }

    private PayslipResponse toResponse(Payslip p) {
        return PayslipResponse.builder()
                .payslipId(p.getPayslipId())
                .employeeId(p.getEmployee().getEmployeeId())
                .employeeName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName())
                .month(p.getMonth())
                .year(p.getYear())
                .basicSalary(p.getBasicSalary())
                .allowances(p.getAllowances())
                .bonus(p.getBonus())
                .deductions(p.getDeductions())
                .tax(p.getTax())
                .netSalary(p.getNetSalary())
                .status(p.getStatus())
                .build();
    }
}