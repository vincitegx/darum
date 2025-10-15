package com.darum.employee_service.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceUnavailableException extends RuntimeException {
    private final String message;
    private final String code;

    public ServiceUnavailableException(String message, String code) {
        super();
        this.message = message;
        this.code = code;
    }
}