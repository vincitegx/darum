package com.darum.employee_service.employee;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeException extends RuntimeException {
    private final String message;
    private final String code;

    public EmployeeException(String message, String code) {
        super();
        this.message = message;
        this.code = code;
    }
}
