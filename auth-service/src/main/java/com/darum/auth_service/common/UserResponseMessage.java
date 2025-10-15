package com.darum.auth_service.common;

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
    public static final Map<String, String> INVALID_REQUEST = getMap("ERR_INVALID_REQUEST", "Fill all required fields");
    public static final Map<String, String> USER_NOT_FOUND = getMap("ERR_USER_NOT_FOUND", "User with email does not exist");
    public static final Map<String, String> INCORRECT_CREDENTIALS = getMap("ERR_INCORRECT_CREDENTIALS", "Incorrect email or password");
    public static final Map<String, String> EMAIL_ALREADY_REGISTERED = getMap("ERR_EMAIL_TAKEN", "This email already exist");
    public static final Map<String, String> ACCOUNT_DISABLED = getMap("ERR_ACCT_DISABLED", "Your account has been disabled, Contact Administrator");
    public static final Map<String, String> ACCOUNT_LOCKED = getMap("ERR_ACCT_LOCKED_15_MIN", "Your account has been locked.");
    public static final Map<String, String> GENERIC_ERROR_RESPONSE = getMap("ERR_GENERIC", "Your request could not be completed, please try again later");
    public static final Map<String, String> TOO_MANY_REQUEST_ERROR = getMap("ERR_TOO_MANY_REQUESTS", "Too many requests. Please try again later.");
    public static final Map<String, String> JWT_EXPIRY_ERROR = getMap("ERR_JWT_EXPIRED", "Your token has expired or is invalid");
    public static final Map<String, String> FORBIDDEN_ERROR = getMap("FORBIDDEN", "You don't have enough permission to access this resource");
    public static final Map<String, String> RT_EXPIRY_ERROR = getMap("-999", "Please login again !!!");
}
