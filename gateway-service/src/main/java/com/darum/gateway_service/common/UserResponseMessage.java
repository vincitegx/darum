package com.darum.gateway_service.common;

import java.util.HashMap;
import java.util.Map;

public final class UserResponseMessage {
    private UserResponseMessage() {
    }

    public static Map<String, String> getMap(String code, String message) {
        Map<String, String> errorMap = new HashMap<>();
        errorMap.put("code", code);
        errorMap.put("message", message);
        return errorMap;
    }
    public static final Map<String, String> INVALID_REQUEST = getMap("ERR_INVALID_REQUEST", "We could not complete this request. Try again later.");
    public static final Map<String, String> GENERIC_ERROR_RESPONSE = getMap("ERR_GENERIC", "Your request could not be completed, please try again later");
    public static final Map<String, String> TOO_MANY_REQUEST_ERROR = getMap("ERR_TOO_MANY_REQUESTS", "Too many requests. Please try again later.");
    public static final Map<String, String> JWT_EXPIRY_ERROR = getMap("ERR_JWT_EXPIRY", "Invalid or expired token");
}
