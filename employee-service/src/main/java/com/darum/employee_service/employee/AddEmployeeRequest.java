package com.darum.employee_service.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddEmployeeRequest {
    @NotBlank(message = "First Name is required")
    private String firstName;
    @NotBlank(message = "Last Name is required")
    private String lastName;
    @NotBlank(message = "Email Name is required")
    @Email(message = "Email is not valid")
    private String email;
    @NotBlank(message = "Employee Status Name is required")
    private String status;
    @NotBlank(message = "Employee Department is required")
    private String departmentId;
    @NotBlank(message = "Password is required")
    private String password;
    private String role;
}
