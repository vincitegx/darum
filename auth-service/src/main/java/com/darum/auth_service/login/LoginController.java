package com.darum.auth_service.login;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.common.CustomUserDetails;
import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.refresh.RefreshTokenService;
import com.darum.auth_service.security.JWTUtil;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.user.UserMapper;
import com.darum.auth_service.user.Users;
import com.darum.auth_service.util.CookieService;
import com.darum.auth_service.util.EncryptionUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Optional;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Auth", description = "Login, Refresh Token & Logout APIs")
public class LoginController {
    private final JWTUtil jwtUtil;
    private final LoginService loginService;
    private final UserMapper userMapper;
    private final CookieService cookieService;
    private final RefreshTokenService refreshTokenService;
    private final ApplicationProperties applicationProperties;

    @Operation(
            summary = "User Login API",
            description = "You can use any of the preconfigured emails as follows: david@example.com, yekini@example.com, babatunde@example.com, micheal@example.com and hr@example.com. Password field remains password for each preconfigured email.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Login Details",
                    content = @Content(
                            schema = @Schema(implementation = LoginRequest.class)
                    )),
            responses = {
                    @ApiResponse(responseCode = "200", description = "User login successful"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping("login")
    public ResponseEntity<JwtResponse> loginUser(@Valid @RequestBody LoginRequest loginRequest, BindingResult bindingResult, HttpServletResponse servletResponse) throws LoginException {
        log.info("Attempting login for user {} in at {} ", EncryptionUtils.maskEmail(loginRequest.getEmail()), ZonedDateTime.now());
        if (bindingResult.hasErrors()) {
            log.error("Invalid login request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new LoginException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new LoginException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        Authentication authentication = loginService.login(loginRequest);
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Users user = customUserDetails.user();
        String token = jwtUtil.generateJwtToken(customUserDetails);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        String refreshToken = refreshTokenService.generateRefreshToken(user);
        long expirationTimeMillis = Instant.now().plusSeconds(applicationProperties.getRefreshTokenValidity()).toEpochMilli();
        cookieService.addCookie(servletResponse, applicationProperties.getRefreshTokenCookie(), refreshToken, expirationTimeMillis);
        UserDTO userDto = userMapper.apply(user);
        log.info("User {} login successful at {} ", user.getPublicId(), ZonedDateTime.now());
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, token)
                .body(new JwtResponse(token, userDto));
    }
}
