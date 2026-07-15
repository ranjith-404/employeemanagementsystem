package com.ems.employeemanagement.service.impl;

import com.ems.employeemanagement.dto.request.DepartmentRequest;
import com.ems.employeemanagement.dto.response.DepartmentResponse;
import com.ems.employeemanagement.entity.Department;
import com.ems.employeemanagement.exception.BusinessRuleException;
import com.ems.employeemanagement.exception.DuplicateResourceException;
import com.ems.employeemanagement.exception.ResourceNotFoundException;
import com.ems.employeemanagement.repository.DepartmentRepository;
import com.ems.employeemanagement.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        if (departmentRepository.existsByDepartmentNameIgnoreCase(request.getDepartmentName())) {
            throw new DuplicateResourceException(
                    "Department '" + request.getDepartmentName() + "' already exists");
        }

        Department department = Department.builder()
                .departmentName(request.getDepartmentName())
                .description(request.getDescription())
                .build();

        Department saved = departmentRepository.save(department);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long departmentId, DepartmentRequest request) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + departmentId));

        // If renaming, make sure the new name isn't already taken by another department
        boolean nameChanged = !department.getDepartmentName()
                .equalsIgnoreCase(request.getDepartmentName());
        if (nameChanged && departmentRepository.existsByDepartmentNameIgnoreCase(request.getDepartmentName())) {
            throw new DuplicateResourceException(
                    "Department '" + request.getDepartmentName() + "' already exists");
        }

        department.setDepartmentName(request.getDepartmentName());
        department.setDescription(request.getDescription());

        Department updated = departmentRepository.save(department);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + departmentId));

        // Business rule: cannot delete a department that still has employees assigned
        if (!department.getEmployees().isEmpty()) {
            throw new BusinessRuleException(
                    "Cannot delete department '" + department.getDepartmentName() +
                            "' — it still has " + department.getEmployees().size() + " employee(s) assigned. " +
                            "Please reassign or remove them first.");
        }

        departmentRepository.delete(department);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + departmentId));
        return toResponse(department);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Entity → DTO mapping, kept private since it's an internal implementation detail
    private DepartmentResponse toResponse(Department department) {
        return DepartmentResponse.builder()
                .departmentId(department.getDepartmentId())
                .departmentName(department.getDepartmentName())
                .description(department.getDescription())
                .employeeCount(department.getEmployees().size())
                .build();
    }
}