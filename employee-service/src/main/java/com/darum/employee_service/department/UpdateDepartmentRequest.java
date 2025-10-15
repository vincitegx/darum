package com.darum.employee_service.department;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDepartmentRequest {
    @NotBlank(message = "Department ID is required")
    private String id;
    @NotBlank(message = "Department Name is required")
    private String name;
}
