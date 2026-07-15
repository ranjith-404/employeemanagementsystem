package com.ems.employeemanagement.controller;

import com.ems.employeemanagement.dto.request.SalaryDetailsRequest;
import com.ems.employeemanagement.dto.response.SalaryDetailsResponse;
import com.ems.employeemanagement.service.SalaryDetailsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salary-details")
@RequiredArgsConstructor
public class SalaryDetailsController {

    private final SalaryDetailsService salaryDetailsService;

    @PostMapping
    public ResponseEntity<SalaryDetailsResponse> setSalaryDetails(
            @Valid @RequestBody SalaryDetailsRequest request) {
        return ResponseEntity.ok(salaryDetailsService.setSalaryDetails(request));
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<SalaryDetailsResponse> getSalaryDetails(@PathVariable Long employeeId) {
        return ResponseEntity.ok(salaryDetailsService.getSalaryDetails(employeeId));
    }
}