package com.darum.auth_service.logout;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.refresh.RefreshTokenService;
import com.darum.auth_service.util.CookieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Auth", description = "Login, Refresh Token & Logout APIs")
public class LogoutController {
    private final RefreshTokenService refreshTokenService;
    private final CookieService cookieService;
    private final ApplicationProperties applicationProperties;
    private final SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

    @Operation(
            summary = "User Logout API",
            description = "Bearer Token retrieved from login will be required for logout, input it in the parameter section with the prefix Bearer ",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "User logout successful"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping("logout")
    public ResponseEntity<Void> logoutUser(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        Optional<Cookie> refreshTokenCookie = cookieService.getCookie(applicationProperties.getRefreshTokenCookie());
        if (refreshTokenCookie.isPresent()) {
            refreshTokenService.deleteRefreshToken(refreshTokenCookie.get().getValue());
            cookieService.clearCookie(response, applicationProperties.getRefreshTokenCookie());
            this.logoutHandler.logout(request, response, authentication);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
