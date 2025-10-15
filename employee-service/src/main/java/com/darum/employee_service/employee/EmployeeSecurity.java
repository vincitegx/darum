package com.darum.employee_service.employee;

import com.darum.employee_service.security.AuthenticatedUser;
import com.darum.employee_service.util.BaseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("employeeSecurity")
@RequiredArgsConstructor
@Slf4j
public class EmployeeSecurity {

    private final EmployeeRepository employeeRepository;

    public boolean hasAccessToEmployee(String employeeId, Authentication authentication) {
        try {
            // Handle null or blank employee ID
            if (employeeId == null || employeeId.isBlank()) {
                log.debug("Employee ID is null or blank");
                return false;
            }

            // Handle null authentication or authentication details
            if (authentication == null || authentication.getDetails() == null) {
                log.debug("Authentication or authentication details are null");
                return false;
            }

            AuthenticatedUser user = (AuthenticatedUser) authentication.getDetails();

            // Handle null user ID
            if (user.getId() == null || user.getId().isBlank()) {
                log.debug("User ID is null or blank");
                return false;
            }

            // Convert UUIDs with proper error handling
            UUID userUUID;
            UUID employeeUUID;

            try {
                userUUID = BaseUtil.convertStringToUUID(user.getId());
                employeeUUID = BaseUtil.convertStringToUUID(employeeId);
            } catch (Exception e) {
                log.debug("Invalid UUID format for user ID: {} or employee ID: {}", user.getId(), employeeId);
                return false;
            }

            return employeeRepository.findByPublicId(employeeUUID)
                    .map(employee -> employee.getUserId().equals(userUUID))
                    .orElse(false);

        } catch (Exception e) {
            log.debug("Error checking employee access for employeeId: {}, error: {}", employeeId, e.getMessage());
            return false;
        }
    }
}
