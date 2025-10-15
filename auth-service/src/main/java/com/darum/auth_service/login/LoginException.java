package com.darum.auth_service.login;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginException extends Exception {
    private final String message;
    private final String code;

    public LoginException(String message, String code) {
        super();
        this.message = message;
        this.code = code;
    }
}
