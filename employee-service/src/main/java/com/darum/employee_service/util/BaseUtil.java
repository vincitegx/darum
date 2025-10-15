package com.darum.employee_service.util;

import com.darum.employee_service.common.UserResponseMessage;
import com.darum.employee_service.employee.EmployeeException;
import com.darum.employee_service.employee.EmployeeStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BaseUtil {

    public static UUID convertStringToUUID(String id){
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new EmployeeException(UserResponseMessage.INVALID_REQUEST.get("code"), UserResponseMessage.INVALID_REQUEST.get("message"));
        }
    }

    public static EmployeeStatus convertStringToEmployeeStatus(String employeeStatus){
        try {
            return EmployeeStatus.valueOf(employeeStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new EmployeeException(UserResponseMessage.INVALID_REQUEST.get("code"),  UserResponseMessage.INVALID_REQUEST.get("message"));
        }
    }
}
