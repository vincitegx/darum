package com.darum.auth_service.login;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.config.TestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Import({TestConfig.class})
public class LoginServiceTest {

    private LoginService loginService;
    private AuthenticationManager authenticationManager;

    @BeforeEach
    void setUp() {
        authenticationManager = mock(AuthenticationManager.class);
        loginService = new LoginService(authenticationManager);
    }

    @Test
    public void login_SuccessfulAuthentication_ReturnsAuthentication() throws LoginException {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");
        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        Authentication result = loginService.login(request);

        assertNotNull(result);
        assertEquals(authentication, result);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    public void login_BadCredentials_ThrowsLoginException() {
        LoginRequest request = new LoginRequest();
        request.setEmail("wrong@example.com");
        request.setPassword("wrongpassword");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));
        LoginException exception = assertThrows(LoginException.class,
                () -> loginService.login(request));

        assertEquals(UserResponseMessage.INCORRECT_CREDENTIALS.get("code"), exception.getCode());
        assertEquals(UserResponseMessage.INCORRECT_CREDENTIALS.get("message"), exception.getMessage());
    }
}