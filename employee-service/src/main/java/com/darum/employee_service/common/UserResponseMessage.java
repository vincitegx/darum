package com.darum.employee_service.common;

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
    public static final Map<String, String> INVALID_REQUEST = getMap("ERR_INVALID_REQUEST", "Fill all required fields with appropriate values");
    public static final Map<String, String> EMPLOYEE_NOT_FOUND = getMap("ERR_EMPLOYEE_NOT_FOUND", "Employee not found");
    public static final Map<String, String> DEPARTMENT_NOT_FOUND = getMap("ERR_DPT_NOT_FOUND", "Department not found with ID");
    public static final Map<String, String> EMAIL_ALREADY_REGISTERED = getMap("ERR_EMAIL_TAKEN", "This email already exist");
    public static final Map<String, String> DEPARTMENT_NAME_ALREADY_EXIST = getMap("ERR_DPT_NAME_TAKEN", "This department name already exists");
    public static final Map<String, String> GENERIC_ERROR_RESPONSE = getMap("ERR_GENERIC", "Your request could not be completed, please try again later");
    public static final Map<String, String> TOO_MANY_REQUEST_ERROR = getMap("ERR_TOO_MANY_REQUESTS", "Too many requests. Please try again later.");
    public static final Map<String, String> JWT_EXPIRY_ERROR = getMap("ERR_JWT_EXPIRED", "Your token has expired or is invalid");
    public static final Map<String, String> FORBIDDEN_ERROR = getMap("FORBIDDEN", "You don't have enough permission to access this resource");
}
