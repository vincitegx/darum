package com.darum.auth_service.login;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.common.CustomUserDetails;
import com.darum.auth_service.config.TestConfig;
import com.darum.auth_service.refresh.RefreshTokenService;
import com.darum.auth_service.security.JWTUtil;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.user.UserMapper;
import com.darum.auth_service.user.Users;
import com.darum.auth_service.util.CookieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoginController.class)
@Import(TestConfig.class)
class LoginControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoginService loginService;

    @MockitoBean
    private JWTUtil jwtUtil;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private CookieService cookieService;

    @MockitoBean
    private ApplicationProperties applicationProperties;

    @Autowired
    private ObjectMapper objectMapper;

    private Users testUser;
    private UUID userUUID;
    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        userUUID = UUID.randomUUID();

        testUser = Users.builder()
                .publicId(userUUID)
                .email("test@example.com")
                .password("encodedPassword")
                .role("USER")
                .createdAt(LocalDateTime.now())
                .build();

        userDTO = new UserDTO();
        userDTO.setId(userUUID.toString());
        userDTO.setEmail("test@example.com");

        when(applicationProperties.getRefreshTokenCookie()).thenReturn("refresh-token");
        when(applicationProperties.getRefreshTokenValidity()).thenReturn(86400L);
    }

    @Test
    void loginUser_ValidCredentials_ReturnsJwtResponse() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");

        CustomUserDetails userDetails = new CustomUserDetails(testUser);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );

        when(loginService.login(any(LoginRequest.class))).thenReturn(authentication);
        when(jwtUtil.generateJwtToken(userDetails)).thenReturn("mock-jwt-token");
        when(refreshTokenService.generateRefreshToken(testUser)).thenReturn("mock-refresh-token");
        when(userMapper.apply(testUser)).thenReturn(userDTO);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.AUTHORIZATION))
                .andExpect(jsonPath("$.authToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.user.id").value(userUUID.toString()))
                .andExpect(jsonPath("$.user.email").value("test@example.com"));

        verify(cookieService).addCookie(any(HttpServletResponse.class), eq("refresh-token"), eq("mock-refresh-token"), anyLong());
    }

    @Test
    void loginUser_InvalidRequest_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginUser_InvalidEmail_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("invalid-email");
        loginRequest.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginUser_LoginException_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password");

        when(loginService.login(any(LoginRequest.class)))
                .thenThrow(new LoginException("Invalid credentials", "INVALID_CREDENTIALS"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}