package com.darum.employee_service.employee;

import com.darum.employee_service.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeSecurityTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeSecurity employeeSecurity;

    private Employee employee;
    private UUID employeeUUID;
    private UUID userUUID;
    private Authentication authentication;
    private AuthenticatedUser authenticatedUser;

    @BeforeEach
    void setUp() {
        employeeUUID = UUID.randomUUID();
        userUUID = UUID.randomUUID();

        employee = Employee.builder()
                .id(1L)
                .publicId(employeeUUID)
                .userId(userUUID)
                .firstName("John")
                .lastName("Doe")
                .employeeStatus(EmployeeStatus.ACTIVE)
                .build();

        authenticatedUser = new AuthenticatedUser(
                userUUID.toString(),
                "john.doe@example.com",
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))
        );

        authentication = mock(Authentication.class);
    }

    @Test
    void hasAccessToEmployee_ShouldReturnTrue_WhenUserOwnsEmployee() {
        when(authentication.getDetails()).thenReturn(authenticatedUser);
        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.of(employee));

        boolean result = employeeSecurity.hasAccessToEmployee(employeeUUID.toString(), authentication);

        assertTrue(result);
        verify(employeeRepository).findByPublicId(employeeUUID);
    }

    @Test
    void hasAccessToEmployee_ShouldReturnFalse_WhenUserDoesNotOwnEmployee() {
        UUID differentUserUUID = UUID.randomUUID();
        AuthenticatedUser differentUser = new AuthenticatedUser(
                differentUserUUID.toString(),
                "different@example.com",
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))
        );
        when(authentication.getDetails()).thenReturn(differentUser);
        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.of(employee));

        boolean result = employeeSecurity.hasAccessToEmployee(employeeUUID.toString(), authentication);

        assertFalse(result);
    }

    @Test
    void hasAccessToEmployee_ShouldReturnFalse_WhenEmployeeNotFound() {
        when(authentication.getDetails()).thenReturn(authenticatedUser);
        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.empty());

        boolean result = employeeSecurity.hasAccessToEmployee(employeeUUID.toString(), authentication);

        assertFalse(result);
    }

    @Test
    void hasAccessToEmployee_ShouldReturnFalse_WhenEmployeeIdIsBlank() {
        assertFalse(employeeSecurity.hasAccessToEmployee("", authentication));
        assertFalse(employeeSecurity.hasAccessToEmployee(null, authentication));

        verify(employeeRepository, never()).findByPublicId(any(UUID.class));
    }

    @Test
    void hasAccessToEmployee_ShouldReturnFalse_WhenInvalidUUIDFormat() {
        when(authentication.getDetails()).thenReturn(authenticatedUser);
        boolean result = employeeSecurity.hasAccessToEmployee("invalid-uuid-format", authentication);

        assertFalse(result);

        verify(employeeRepository, never()).findByPublicId(any(UUID.class));
    }
}