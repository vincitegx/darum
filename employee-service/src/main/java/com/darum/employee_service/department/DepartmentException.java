package com.darum.employee_service.department;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentException extends RuntimeException {
    private final String message;
    private final String code;

    public DepartmentException(String message, String code) {
        super();
        this.message = message;
        this.code = code;
    }
}
