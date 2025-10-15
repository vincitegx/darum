package com.darum.employee_service.auth;

import com.darum.employee_service.util.EncryptionUtils;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {
    private String email;
    private String role;
    private String password;

    @Override
    public String toString() {
        return "CreateUserRequest{" +
                "email='" + EncryptionUtils.maskEmail(email) + '\'' +
                '}';
    }
}
