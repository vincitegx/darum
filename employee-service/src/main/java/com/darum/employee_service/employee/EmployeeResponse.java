package com.darum.employee_service.employee;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EmployeeResponse {
    private String id;
    private String userId;
    private String firstName;
    private String lastName;
    private String status;
    private LocalDateTime createdAt;
}
