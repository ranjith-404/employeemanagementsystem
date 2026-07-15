package com.ems.employeemanagement.service;

import com.ems.employeemanagement.dto.request.DepartmentRequest;
import com.ems.employeemanagement.dto.response.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse createDepartment(DepartmentRequest request);
    DepartmentResponse updateDepartment(Long departmentId, DepartmentRequest request);
    void deleteDepartment(Long departmentId);
    DepartmentResponse getDepartmentById(Long departmentId);
    List<DepartmentResponse> getAllDepartments();
}