package com.darum.employee_service.department;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddDepartmentRequest {
    @NotBlank(message = "Department Name is required")
    private String name;
}
