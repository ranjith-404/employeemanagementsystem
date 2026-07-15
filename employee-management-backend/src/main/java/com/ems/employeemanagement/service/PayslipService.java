package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.request.PayslipGenerateRequest;
import com.ems.employeemanagement.dto.response.PayslipResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PayslipService {
    PayslipResponse generatePayslip(PayslipGenerateRequest request);
    Page<PayslipResponse> getPayslipHistory(Long employeeId, Pageable pageable);
    PayslipResponse getPayslipById(Long payslipId);
}