package com.darum.employee_service.employee;

import com.darum.employee_service.department.Department;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class EmployeeMapper implements Function<Employee, EmployeeResponse> {

    @Override
    public EmployeeResponse apply(Employee employee) {
        EmployeeResponse employeeResponse = new EmployeeResponse();
        employeeResponse.setId(String.valueOf(employee.getPublicId()));
        employeeResponse.setFirstName(employee.getFirstName());
        employeeResponse.setLastName(employee.getLastName());
        employeeResponse.setUserId(employee.getUserId().toString());
        employeeResponse.setStatus(employee.getEmployeeStatus().name());
        employeeResponse.setCreatedAt(employee.getCreatedAt());
        return employeeResponse;
    }

    public Employee toEntity(AddEmployeeRequest request, EmployeeStatus employeeStatus, Department department, UUID userUUID) {
        return Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .employeeStatus(employeeStatus)
                .department(department)
                .userId(userUUID)
                .build();
    }
}
