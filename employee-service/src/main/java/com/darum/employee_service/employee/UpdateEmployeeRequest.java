package com.darum.employee_service.employee;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEmployeeRequest {
    @NotBlank(message = "Employee ID is required")
    private String employeeId;
    @NotBlank(message = "First Name is required")
    private String firstName;
    @NotBlank(message = "Last Name is required")
    private String lastName;
    @NotBlank(message = "Employee Status is required")
    private String status;
    @NotBlank(message = "Employee Department is required")
    private String departmentId;
}
