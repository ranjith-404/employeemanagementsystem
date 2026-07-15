package com.ems.employeemanagement.controller;

import com.ems.employeemanagement.dto.response.LeaveBalanceResponse;
import com.ems.employeemanagement.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-balances")
@RequiredArgsConstructor
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    @GetMapping("/{employeeId}")
    public ResponseEntity<List<LeaveBalanceResponse>> getBalances(
            @PathVariable Long employeeId,
            @RequestParam int year) {
        return ResponseEntity.ok(leaveBalanceService.getBalances(employeeId, year));
    }

    @PostMapping("/{employeeId}/initialize")
    public ResponseEntity<Void> initialize(
            @PathVariable Long employeeId,
            @RequestParam int year) {
        leaveBalanceService.initializeYearlyBalances(employeeId, year);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}