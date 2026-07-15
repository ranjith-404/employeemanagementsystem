package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.request.SalaryDetailsRequest;
import com.ems.employeemanagement.dto.response.SalaryDetailsResponse;

public interface SalaryDetailsService {
    SalaryDetailsResponse setSalaryDetails(SalaryDetailsRequest request);
    SalaryDetailsResponse getSalaryDetails(Long employeeId);
}