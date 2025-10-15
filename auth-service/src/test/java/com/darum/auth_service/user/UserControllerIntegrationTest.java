package com.darum.auth_service.user;

import com.darum.auth_service.config.TestConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.UUID;

@WebMvcTest(UserController.class)
@Import(TestConfig.class)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private CreateUserRequest createUserRequest;
    private UUID userUUID;

    @BeforeEach
    void setUp() {
        userUUID = UUID.randomUUID();

        createUserRequest = new CreateUserRequest();
        createUserRequest.setEmail("newuser@example.com");
        createUserRequest.setPassword("encodedPassword");
        createUserRequest.setRole("ROLE_USER");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_ValidRequest_ReturnsOk() throws Exception {
        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(userUUID.toString());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string(userUUID.toString()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_UserAlreadyExists_ReturnsConflict() throws Exception {
        when(userService.createUser(any(CreateUserRequest.class)))
                .thenThrow(new UserAlreadyExistsException("Email already registered", "EMAIL_EXISTS"));
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email already registered"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createUser_InvalidRequest_ReturnsBadRequest() throws Exception {
        CreateUserRequest invalidRequest = new CreateUserRequest();
        invalidRequest.setEmail("invalid-email");
        invalidRequest.setPassword("password");
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER") // Non-admin role
    void createUser_WithoutAdminRole_ReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createUserRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_ValidRequest_ReturnsNoContent() throws Exception {
        doNothing().when(userService).deleteUser(userUUID.toString());
        mockMvc.perform(delete("/api/users/{userId}", userUUID))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(userUUID.toString());
    }


    @Test
    @WithMockUser(roles = "USER")
    void deleteUser_WithoutAdminRole_ReturnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/users/{userId}", userUUID))
                .andExpect(status().isForbidden());
    }
}