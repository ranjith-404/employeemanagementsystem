package com.ems.employeemanagement.repository;

import com.ems.employeemanagement.entity.Employee;
import com.ems.employeemanagement.entity.enums.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    Optional<Employee> findByEmail(String email);

    // Simple derived query: all employees belonging to a department, paginated
    Page<Employee> findByDepartment_DepartmentId(Long departmentId, Pageable pageable);

    // Filter by status, paginated (e.g., only ACTIVE employees)
    Page<Employee> findByStatus(EmployeeStatus status, Pageable pageable);

    // Custom JPQL query for the "Search Employee" feature —
    // searches across first name, last name, and email in one query
    @Query("""
        SELECT e FROM Employee e
        WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.lastName)  LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(e.email)     LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Employee> searchEmployees(@Param("keyword") String keyword, Pageable pageable);
}