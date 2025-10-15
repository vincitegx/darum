package com.darum.employee_service.employee;

import com.darum.employee_service.config.TestSecurityConfig;
import com.darum.employee_service.event.EmployeeCreatedEvent;
import com.darum.employee_service.notification.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(TestSecurityConfig.class)
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    @Qualifier("employeeSecurity")
    private EmployeeSecurity employeeSecurity;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeResponse employeeResponse;
    private UUID employeeUUID;
    private UUID userUUID;
    private UUID departmentUUID;

    @BeforeEach
    void setUp() {
        employeeUUID = UUID.randomUUID();
        userUUID = UUID.randomUUID();
        departmentUUID = UUID.randomUUID();

        employeeResponse = new EmployeeResponse();
        employeeResponse.setId(employeeUUID.toString());
        employeeResponse.setUserId(userUUID.toString());
        employeeResponse.setFirstName("John");
        employeeResponse.setLastName("Doe");
        employeeResponse.setStatus("ACTIVE");
        employeeResponse.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmployeeById_ShouldReturnEmployee_WhenAdminRole() throws Exception {
        when(employeeService.getEmployeeById(employeeUUID.toString()))
                .thenReturn(employeeResponse);

        mockMvc.perform(get("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.id").value(employeeUUID.toString()));
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "EMPLOYEE")
    void getEmployeeById_ShouldReturnEmployee_WhenEmployeeHasAccess() throws Exception {
        when(employeeService.getEmployeeById(employeeUUID.toString()))
                .thenReturn(employeeResponse);
        when(employeeSecurity.hasAccessToEmployee(eq(employeeUUID.toString()), any(Authentication.class)))
                .thenReturn(true);
        mockMvc.perform(get("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "EMPLOYEE")
    void getEmployeeById_ShouldReturnForbidden_WhenEmployeeNoAccess() throws Exception {
        when(employeeSecurity.hasAccessToEmployee(eq(employeeUUID.toString()), any(Authentication.class)))
                .thenReturn(false);

        mockMvc.perform(get("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmployeeById_ShouldReturnBadRequest_WhenInvalidId() throws Exception {
        when(employeeService.getEmployeeById("invalid-uuid"))
                .thenThrow(new EmployeeException("Invalid employee ID", "INVALID_REQUEST"));
        mockMvc.perform(get("/api/employees/{employeeId}", "invalid-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_ShouldReturnNoContent_WhenValidId() throws Exception {
        doNothing().when(employeeService).deleteEmployee(employeeUUID.toString());

        mockMvc.perform(delete("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployee(employeeUUID.toString());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_ShouldReturnBadRequest_WhenInvalidUUID() throws Exception {
        doThrow(new EmployeeException("Invalid employee ID", "INVALID_REQUEST"))
                .when(employeeService).deleteEmployee("invalid-uuid");

        mockMvc.perform(delete("/api/employees/{employeeId}", "invalid-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "employee@example.com", roles = "EMPLOYEE")
    void getEmployeeById_ShouldUseSecurityMethod_WhenEmployeeRole() throws Exception {
        when(employeeService.getEmployeeById(employeeUUID.toString()))
                .thenReturn(employeeResponse);
        when(employeeSecurity.hasAccessToEmployee(eq(employeeUUID.toString()), any(Authentication.class)))
                .thenReturn(true);
        mockMvc.perform(get("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isOk());
        verify(employeeSecurity).hasAccessToEmployee(eq(employeeUUID.toString()), any(Authentication.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_ShouldReturnCreated_WhenValidRequest() throws Exception {
        AddEmployeeRequest request = new AddEmployeeRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setEmail("jane.smith@example.com");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentUUID.toString());
        request.setPassword("password");
        request.setRole("ROLE_EMPLOYEE");

        when(employeeService.addEmployee(any(AddEmployeeRequest.class)))
                .thenReturn(employeeResponse);
        doNothing().when(notificationService).sendNotification(any(EmployeeCreatedEvent.class));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.id").value(employeeUUID.toString()));

        verify(notificationService).sendNotification(any(EmployeeCreatedEvent.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        AddEmployeeRequest request = new AddEmployeeRequest();
        request.setFirstName("");
        request.setLastName("Smith");
        request.setEmail("invalid-email");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentUUID.toString());
        request.setPassword("password");
        request.setRole("ROLE_EMPLOYEE");
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void createEmployee_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        AddEmployeeRequest request = new AddEmployeeRequest();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setEmail("jane.smith@example.com");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentUUID.toString());
        request.setPassword("password");
        request.setRole("ROLE_EMPLOYEE");
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEmployee_ShouldReturnUpdatedEmployee_WhenValidRequest() throws Exception {
        UpdateEmployeeRequest request = new UpdateEmployeeRequest();
        request.setEmployeeId(employeeUUID.toString());
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentUUID.toString());

        when(employeeService.updateEmployee(any(UpdateEmployeeRequest.class)))
                .thenReturn(employeeResponse);

        mockMvc.perform(put("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void updateEmployee_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        UpdateEmployeeRequest request = new UpdateEmployeeRequest();
        request.setEmployeeId(employeeUUID.toString());
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setStatus("ACTIVE");
        request.setDepartmentId(departmentUUID.toString());

        mockMvc.perform(put("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteEmployee_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        mockMvc.perform(delete("/api/employees/{employeeId}", employeeUUID))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllEmployees_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void getEmployeesByDepartment_ShouldReturnForbidden_WhenNotManager() throws Exception {
        mockMvc.perform(get("/api/employees/department"))
                .andExpect(status().isForbidden());
    }
}