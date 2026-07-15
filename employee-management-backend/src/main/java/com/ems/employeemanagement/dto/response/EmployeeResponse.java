package com.ems.employeemanagement.dto.response;

import com.ems.employeemanagement.entity.enums.EmployeeStatus;
import com.ems.employeemanagement.entity.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {
    private Long employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private Gender gender;
    private LocalDate dateOfJoining;
    private String designation;
    private Long departmentId;
    private String departmentName;
    private String photoUrl;
    private EmployeeStatus status;
}