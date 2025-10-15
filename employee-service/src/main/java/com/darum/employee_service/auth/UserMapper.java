package com.darum.employee_service.auth;

import com.darum.employee_service.employee.AddEmployeeRequest;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class UserMapper implements Function<AddEmployeeRequest, CreateUserRequest> {
    @Override
    public CreateUserRequest apply(AddEmployeeRequest request) {
        CreateUserRequest user = new CreateUserRequest();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        return user;
    }
}
