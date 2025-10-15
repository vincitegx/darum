package com.darum.auth_service.login;

import com.darum.auth_service.user.UserDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class JwtResponse {

    private String authToken;
    private UserDTO user;

    public JwtResponse(String authToken, UserDTO user) {
        this.authToken = authToken;
        this.user = user;
    }
}
