package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.request.LeaveDecisionRequest;
import com.ems.employeemanagement.dto.request.LeaveRequest;
import com.ems.employeemanagement.dto.response.LeaveResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeaveService {
    LeaveResponse applyLeave(LeaveRequest request);
    LeaveResponse approveLeave(Long leaveId, LeaveDecisionRequest decision);
    LeaveResponse rejectLeave(Long leaveId, LeaveDecisionRequest decision);
    Page<LeaveResponse> getLeaveHistory(Long employeeId, Pageable pageable);
    Page<LeaveResponse> getPendingLeaves(Pageable pageable);
}