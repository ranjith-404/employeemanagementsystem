package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.response.LeaveBalanceResponse;

import java.util.List;

public interface LeaveBalanceService {
    List<LeaveBalanceResponse> getBalances(Long employeeId, int year);
    void initializeYearlyBalances(Long employeeId, int year);
}