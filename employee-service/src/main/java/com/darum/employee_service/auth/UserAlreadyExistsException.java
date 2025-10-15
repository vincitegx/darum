package com.darum.employee_service.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAlreadyExistsException extends RuntimeException {
    private final String message;
    private final String code;

    public UserAlreadyExistsException(String message, String code) {
        super();
        this.message = message;
        this.code = code;
    }
}