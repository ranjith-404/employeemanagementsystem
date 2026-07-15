package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.request.EmployeeRequest;
import com.ems.employeemanagement.dto.response.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);
    EmployeeResponse updateEmployee(Long employeeId, EmployeeRequest request);
    void deleteEmployee(Long employeeId);
    EmployeeResponse getEmployeeById(Long employeeId);
    Page<EmployeeResponse> getAllEmployees(Pageable pageable);
    Page<EmployeeResponse> searchEmployees(String keyword, Pageable pageable);
    EmployeeResponse updateEmployeePhoto(Long employeeId, String photoUrl);
}