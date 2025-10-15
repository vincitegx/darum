package com.darum.auth_service.user;

import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class UserMapper implements Function<Users, UserDTO> {

    @Override
    public UserDTO apply(Users user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(String.valueOf(user.getPublicId()));
        userDTO.setEmail(user.getEmail());
        return userDTO;
    }
}
