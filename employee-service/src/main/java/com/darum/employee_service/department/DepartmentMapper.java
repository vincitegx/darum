package com.darum.employee_service.department;

import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class DepartmentMapper implements Function<Department, DepartmentResponse> {

    @Override
    public DepartmentResponse apply(Department department) {
        DepartmentResponse departmentResponse = new DepartmentResponse();
        departmentResponse.setId(String.valueOf(department.getPublicId()));
        departmentResponse.setName(department.getName());
        return departmentResponse;
    }

}
