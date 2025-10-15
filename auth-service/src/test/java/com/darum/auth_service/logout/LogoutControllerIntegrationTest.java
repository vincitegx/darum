package com.darum.auth_service.logout;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.config.TestConfig;
import com.darum.auth_service.refresh.RefreshTokenService;
import com.darum.auth_service.util.CookieService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LogoutController.class)
@Import(TestConfig.class)
@WithMockUser(username = "test@example.com", roles = "USER")
class LogoutControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private CookieService cookieService;

    @MockitoBean
    private ApplicationProperties applicationProperties;

    @BeforeEach
    void setUp() {
        when(applicationProperties.getRefreshTokenCookie()).thenReturn("refresh-token");
    }

    @Test
    void logoutUser_WithRefreshTokenCookie_ReturnsOk() throws Exception {
        String refreshToken = "valid-refresh-token";
        Cookie refreshTokenCookie = new Cookie("refresh-token", refreshToken);

        when(cookieService.getCookie("refresh-token")).thenReturn(Optional.of(refreshTokenCookie));

        mockMvc.perform(post("/api/auth/logout")
                        .cookie(refreshTokenCookie))
                .andExpect(status().isOk());

        verify(refreshTokenService).deleteRefreshToken(refreshToken);
        verify(cookieService).clearCookie(any(HttpServletResponse.class), eq("refresh-token"));
    }

    @Test
    void logoutUser_WithoutRefreshTokenCookie_ReturnsOk() throws Exception {
        when(cookieService.getCookie("refresh-token")).thenReturn(Optional.empty());
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());

        verify(refreshTokenService, never()).deleteRefreshToken(anyString());
        verify(cookieService, never()).clearCookie(any(HttpServletResponse.class), anyString());
    }
}