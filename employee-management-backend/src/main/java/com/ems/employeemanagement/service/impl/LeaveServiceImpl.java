package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.request.LeaveDecisionRequest;
import com.ems.employeemanagement.dto.request.LeaveRequest;
import com.ems.employeemanagement.dto.response.LeaveResponse;
import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.Leave;
import com.ems.employeemanagement.entity.LeaveBalance;
import com.ems.employeemanagement.entity.User;
import com.ems.employeemanagement.entity.enums.LeaveStatus;
import com.ems.employeemanagement.exception.BusinessRuleException;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.EmployeeRepository;
import com.ems.employeemanagement.repository.LeaveBalanceRepository;
import com.ems.employeemanagement.repository.LeaveRepository;
import com.ems.employeemanagement.repository.UserRepository;
import com.ems.employeemanagement.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public LeaveResponse applyLeave(LeaveRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleException("End date cannot be before start date");
        }

        long requestedDays = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        int year = request.getStartDate().getYear();

        // Business rule: cannot apply for more days than remaining balance allows
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployee_EmployeeIdAndLeaveTypeAndYear(
                        employee.getEmployeeId(), request.getLeaveType(), year)
                .orElseThrow(() -> new BusinessRuleException(
                        "No leave balance configured for " + request.getLeaveType() + " in " + year));

        long remaining = balance.getTotalLeaves() - balance.getUsedLeaves();
        if (requestedDays > remaining) {
            throw new BusinessRuleException(
                    "Insufficient leave balance. Requested " + requestedDays +
                            " day(s), but only " + remaining + " remaining for " + request.getLeaveType());
        }

        Leave leave = Leave.builder()
                .employee(employee)
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        return toResponse(leaveRepository.save(leave));
    }

    @Override
    @Transactional
    public LeaveResponse approveLeave(Long leaveId, LeaveDecisionRequest decision) {
        Leave leave = getPendingLeaveOrThrow(leaveId);
        User approver = userRepository.findById(decision.getApproverUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Approver user not found with id: " + decision.getApproverUserId()));

        long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
        int year = leave.getStartDate().getYear();

        // Deduct from the balance ONLY at approval time — a pending leave
        // does not consume balance, since it might get rejected
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployee_EmployeeIdAndLeaveTypeAndYear(
                        leave.getEmployee().getEmployeeId(), leave.getLeaveType(), year)
                .orElseThrow(() -> new BusinessRuleException("Leave balance record missing"));

        balance.setUsedLeaves(balance.getUsedLeaves() + (int) days);
        leaveBalanceRepository.save(balance);

        leave.setStatus(LeaveStatus.APPROVED);
        leave.setApprovedBy(approver);
        leave.setRemarks(decision.getRemarks());

        return toResponse(leaveRepository.save(leave));
    }

    @Override
    @Transactional
    public LeaveResponse rejectLeave(Long leaveId, LeaveDecisionRequest decision) {
        Leave leave = getPendingLeaveOrThrow(leaveId);
        User approver = userRepository.findById(decision.getApproverUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Approver user not found with id: " + decision.getApproverUserId()));

        // No balance deduction on rejection — the days are simply never consumed
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setApprovedBy(approver);
        leave.setRemarks(decision.getRemarks());

        return toResponse(leaveRepository.save(leave));
    }

    private Leave getPendingLeaveOrThrow(Long leaveId) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found with id: " + leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessRuleException(
                    "Leave request has already been " + leave.getStatus().name().toLowerCase() +
                            " — cannot change decision");
        }
        return leave;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveResponse> getLeaveHistory(Long employeeId, Pageable pageable) {
        return leaveRepository.findByEmployee_EmployeeId(employeeId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveResponse> getPendingLeaves(Pageable pageable) {
        return leaveRepository.findByStatus(LeaveStatus.PENDING, pageable).map(this::toResponse);
    }

    private LeaveResponse toResponse(Leave leave) {
        long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
        return LeaveResponse.builder()
                .leaveId(leave.getLeaveId())
                .employeeId(leave.getEmployee().getEmployeeId())
                .employeeName(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName())
                .leaveType(leave.getLeaveType())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .numberOfDays(days)
                .reason(leave.getReason())
                .status(leave.getStatus())
                .approverName(leave.getApprovedBy() != null ? leave.getApprovedBy().getUsername() : null)
                .remarks(leave.getRemarks())
                .build();
    }
}