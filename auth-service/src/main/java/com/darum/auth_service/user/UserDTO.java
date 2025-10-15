package com.darum.auth_service.user;

import com.darum.auth_service.util.EncryptionUtils;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
    private String id;
    private String email;

    @Override
    public String toString() {
        return "UserDTO{" +
                "id='" + id + '\'' +
                ", email='" + EncryptionUtils.maskEmail(email) + '\'' +
                '}';
    }
}
