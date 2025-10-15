package com.darum.auth_service.refresh;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.config.TestConfig;
import com.darum.auth_service.login.JwtResponse;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.util.CookieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RefreshTokenController.class)
@Import(TestConfig.class)
class RefreshTokenControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private ApplicationProperties applicationProperties;

    @MockitoBean
    private CookieService cookieService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDTO userDTO;
    private UUID userUUID;

    @BeforeEach
    void setUp() {
        userUUID = UUID.randomUUID();

        userDTO = new UserDTO();
        userDTO.setId(userUUID.toString());
        userDTO.setEmail("test@example.com");
    }

    @Test
    void refreshToken_ValidTokenInCookie_ReturnsNewJwt() throws Exception {
        String refreshToken = "valid-refresh-token";
        JwtResponse jwtResponse = new JwtResponse("new-jwt-token", userDTO);

        when(refreshTokenService.existByToken(refreshToken)).thenReturn(true);
        when(refreshTokenService.refreshToken(userDTO, refreshToken)).thenReturn(jwtResponse);
        mockMvc.perform(post("/api/auth/refresh/token")
                        .cookie(new Cookie("refresh-token", refreshToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void refreshToken_ValidTokenInHeader_ReturnsNewJwt() throws Exception {
        String refreshToken = "valid-refresh-token";
        JwtResponse jwtResponse = new JwtResponse("new-jwt-token", userDTO);

        when(refreshTokenService.existByToken(refreshToken)).thenReturn(true);
        when(refreshTokenService.refreshToken(userDTO, refreshToken)).thenReturn(jwtResponse);
        mockMvc.perform(post("/api/auth/refresh/token")
                        .header("refresh-token", refreshToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk());
    }

    @Test
    void refreshToken_MissingToken_ReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/auth/refresh/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
        verify(refreshTokenService, never()).existByToken(anyString());
        verify(refreshTokenService, never()).refreshToken(any(), anyString());
    }

    @Test
    void refreshToken_InvalidToken_ReturnsForbidden() throws Exception {
        String invalidToken = "invalid-token";
        when(refreshTokenService.existByToken(invalidToken)).thenReturn(false);
        mockMvc.perform(post("/api/auth/refresh/token")
                        .header("refresh-token", invalidToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
        verify(refreshTokenService, never()).refreshToken(any(), anyString());
    }

    @Test
    void refreshToken_MissingUser_ReturnsForbidden() throws Exception {
        String refreshToken = "valid-token";
        mockMvc.perform(post("/api/auth/refresh/token")
                        .header("refresh-token", refreshToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")) // Empty user object - user.getId() will be null
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
        verify(refreshTokenService, never()).existByToken(anyString());
        verify(refreshTokenService, never()).refreshToken(any(), anyString());
    }

    @Test
    void refreshToken_NullUser_ReturnsForbidden() throws Exception {
        String refreshToken = "valid-token";
        mockMvc.perform(post("/api/auth/refresh/token")
                        .header("refresh-token", refreshToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
        verify(refreshTokenService, never()).existByToken(anyString());
        verify(refreshTokenService, never()).refreshToken(any(), anyString());
    }

    @Test
    void refreshToken_UserWithNullId_ReturnsForbidden() throws Exception {
        String refreshToken = "valid-token";
        UserDTO userWithNullId = new UserDTO();
        userWithNullId.setEmail("test@example.com");
        mockMvc.perform(post("/api/auth/refresh/token")
                        .header("refresh-token", refreshToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userWithNullId)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").exists());
        verify(refreshTokenService, never()).existByToken(anyString());
        verify(refreshTokenService, never()).refreshToken(any(), anyString());
    }
}