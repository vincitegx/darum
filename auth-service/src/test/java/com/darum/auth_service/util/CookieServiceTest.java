package com.darum.auth_service.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CookieServiceTest {

    private CookieService cookieService;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        cookieService = new CookieService(request);
    }

    @Test
    public void addCookie_ValidParameters_AddsCookieToResponse() {
        String name = "test-cookie";
        String value = "test-value";
        long maxAgeSeconds = 3600L;
        cookieService.addCookie(response, name, value, maxAgeSeconds);

        verify(response).addCookie(argThat(cookie ->
                name.equals(cookie.getName()) &&
                        value.equals(cookie.getValue()) &&
                        (int) maxAgeSeconds == cookie.getMaxAge() &&
                        cookie.isHttpOnly() &&
                        "Strict".equals(cookie.getAttribute("SameSite"))
        ));
    }

    @Test
    public void getCookie_CookieExists_ReturnsCookie() {
        String cookieName = "existing-cookie";
        Cookie expectedCookie = new Cookie(cookieName, "cookie-value");
        when(request.getCookies()).thenReturn(new Cookie[]{expectedCookie});

        Optional<Cookie> result = cookieService.getCookie(cookieName);

        assertTrue(result.isPresent());
        assertEquals(expectedCookie, result.get());
    }

    @Test
    public void getCookie_CookieDoesNotExist_ReturnsEmpty() {
        when(request.getCookies()).thenReturn(new Cookie[]{
                new Cookie("other-cookie", "value")
        });

        Optional<Cookie> result = cookieService.getCookie("non-existent");

        assertFalse(result.isPresent());
    }

    @Test
    public void getCookie_NoCookies_ReturnsEmpty() {
        when(request.getCookies()).thenReturn(null);

        Optional<Cookie> result = cookieService.getCookie("any-cookie");

        assertFalse(result.isPresent());
    }

    @Test
    public void clearCookie_ValidName_ClearsCookie() {
        String cookieName = "cookie-to-clear";

        cookieService.clearCookie(response, cookieName);

        verify(response).addCookie(argThat(cookie ->
                cookieName.equals(cookie.getName()) &&
                        cookie.getMaxAge() == 0 &&
                        cookie.getValue() == null
        ));
    }
}