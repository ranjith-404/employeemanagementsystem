package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.response.LeaveBalanceResponse;
import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.LeaveBalance;
import com.ems.employeemanagement.entity.enums.LeaveType;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.EmployeeRepository;
import com.ems.employeemanagement.repository.LeaveBalanceRepository;
import com.ems.employeemanagement.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveBalanceServiceImpl implements LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;

    // Default annual allocation per leave type — a real system might make this
    // configurable per company policy; we hardcode it here for simplicity
    private static final int DEFAULT_SICK = 10;
    private static final int DEFAULT_CASUAL = 12;
    private static final int DEFAULT_EARNED = 15;
    private static final int DEFAULT_UNPAID = 0;

    @Override
    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getBalances(Long employeeId, int year) {
        return leaveBalanceRepository.findByEmployee_EmployeeIdAndYear(employeeId, year)
                .stream()
                .map(b -> LeaveBalanceResponse.builder()
                        .leaveType(b.getLeaveType())
                        .totalLeaves(b.getTotalLeaves())
                        .usedLeaves(b.getUsedLeaves())
                        .remainingLeaves(b.getTotalLeaves() - b.getUsedLeaves())
                        .year(b.getYear())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void initializeYearlyBalances(Long employeeId, int year) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        createIfMissing(employee, LeaveType.SICK, DEFAULT_SICK, year);
        createIfMissing(employee, LeaveType.CASUAL, DEFAULT_CASUAL, year);
        createIfMissing(employee, LeaveType.EARNED, DEFAULT_EARNED, year);
        createIfMissing(employee, LeaveType.UNPAID, DEFAULT_UNPAID, year);
    }

    private void createIfMissing(Employee employee, LeaveType type, int total, int year) {
        boolean exists = leaveBalanceRepository
                .findByEmployee_EmployeeIdAndLeaveTypeAndYear(employee.getEmployeeId(), type, year)
                .isPresent();

        if (!exists) {
            LeaveBalance balance = LeaveBalance.builder()
                    .employee(employee)
                    .leaveType(type)
                    .totalLeaves(total)
                    .usedLeaves(0)
                    .year(year)
                    .build();
            leaveBalanceRepository.save(balance);
        }
    }
}