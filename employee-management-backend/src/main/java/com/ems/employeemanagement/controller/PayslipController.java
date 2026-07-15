package com.ems.employeemanagement.controller;

import com.ems.employeemanagement.dto.request.PayslipGenerateRequest;
import com.ems.employeemanagement.dto.response.PayslipResponse;
import com.ems.employeemanagement.service.PayslipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payslips")
@RequiredArgsConstructor
public class PayslipController {

    private final PayslipService payslipService;

    @PostMapping("/generate")
    public ResponseEntity<PayslipResponse> generate(@Valid @RequestBody PayslipGenerateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(payslipService.generatePayslip(request));
    }

    @GetMapping("/{payslipId}")
    public ResponseEntity<PayslipResponse> getById(@PathVariable Long payslipId) {
        return ResponseEntity.ok(payslipService.getPayslipById(payslipId));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<Page<PayslipResponse>> getHistory(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                payslipService.getPayslipHistory(employeeId, PageRequest.of(page, size)));
    }
}