package com.darum.auth_service.util;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.user.UserException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BaseUtil {

    public static UUID convertStringToUUID(String id){
        try {
            return UUID.fromString(id);
        } catch (Exception e) {
            throw new UserException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
    }
}
