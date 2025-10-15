package com.darum.employee_service.util;

import com.darum.employee_service.department.Department;
import com.darum.employee_service.employee.AddEmployeeRequest;
import com.darum.employee_service.employee.Employee;
import com.darum.employee_service.employee.EmployeeStatus;

import java.util.UUID;

public class TestDataGenerator {

    public static Department createDepartment() {
        Department department = new Department();
        department.setName("Test Department");
        return department;
    }

    public static Employee createEmployee(Department department) {
        return Employee.builder()
                .userId(UUID.randomUUID())
                .firstName("Test")
                .lastName("Employee")
                .employeeStatus(EmployeeStatus.ACTIVE)
                .department(department)
                .build();
    }

    public static AddEmployeeRequest createAddEmployeeRequest(String departmentId) {
        AddEmployeeRequest request = new AddEmployeeRequest();
        request.setFirstName("Test");
        request.setLastName("Employee");
        request.setEmail("test.employee@example.com");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentId);
        request.setPassword("password");
        request.setRole("ROLE_EMPLOYEE");
        return request;
    }
}
