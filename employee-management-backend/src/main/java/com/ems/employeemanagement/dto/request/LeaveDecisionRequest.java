package com.ems.employeemanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeaveDecisionRequest {

    @NotNull(message = "Approver (admin user) is required")
    private Long approverUserId;

    private String remarks;
}