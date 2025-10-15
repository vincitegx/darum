package com.darum.auth_service.login;

import com.darum.auth_service.util.EncryptionUtils;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @Email(message = "Invalid email format")
    @NotEmpty(message = "Email is required")
    private String email;
    @NotEmpty(message = "Password is required")
    private String password;

    @Override
    public String toString() {
        return "LoginRequest{" +
                "email='" + EncryptionUtils.maskEmail(email) + '\'' +
                '}';
    }
}

