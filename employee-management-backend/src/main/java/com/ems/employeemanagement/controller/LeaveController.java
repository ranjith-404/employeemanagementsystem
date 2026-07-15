package com.ems.employeemanagement.controller;

import com.ems.employeemanagement.dto.request.LeaveDecisionRequest;
import com.ems.employeemanagement.dto.request.LeaveRequest;
import com.ems.employeemanagement.dto.response.LeaveResponse;
import com.ems.employeemanagement.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<LeaveResponse> applyLeave(@Valid @RequestBody LeaveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveService.applyLeave(request));
    }

    @PutMapping("/{leaveId}/approve")
    public ResponseEntity<LeaveResponse> approveLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveDecisionRequest decision) {
        return ResponseEntity.ok(leaveService.approveLeave(leaveId, decision));
    }

    @PutMapping("/{leaveId}/reject")
    public ResponseEntity<LeaveResponse> rejectLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveDecisionRequest decision) {
        return ResponseEntity.ok(leaveService.rejectLeave(leaveId, decision));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<Page<LeaveResponse>> getHistory(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(leaveService.getLeaveHistory(employeeId, PageRequest.of(page, size)));
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<LeaveResponse>> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(leaveService.getPendingLeaves(PageRequest.of(page, size)));
    }
}