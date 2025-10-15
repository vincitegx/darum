package com.darum.auth_service.refresh;

import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.login.JwtResponse;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.util.CookieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Login, Refresh Token & Logout APIs")
public class RefreshTokenController {
    private final RefreshTokenService refreshTokenService;
    private final ApplicationProperties applicationProperties;
    private final CookieService cookieService;
    private static final String REFRESH_TOKEN_COOKIE = "refresh-token";

    @Operation(
            summary = "Refresh JWT API",
            description = "If your JWT expired, hit this endpoint and pass your user info including ID and email to get a new JWT",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User Details",
                    content = @Content(
                            schema = @Schema(implementation = UserDTO.class)
                    )),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Refresh successful"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping("refresh/token")
    public ResponseEntity<JwtResponse> refreshToken(@RequestBody(required = false) UserDTO user,
                                                    @CookieValue(value = "refresh-token", required = false) String refreshTokenFromCookie,
                                                    @RequestHeader(value = "refresh-token", required = false) String refreshTokenFromHeader                                            ) throws RefreshFailedException {
        if (user == null || user.getId() == null) {
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"),
                    UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }

        String refreshToken = refreshTokenFromCookie != null ? refreshTokenFromCookie : refreshTokenFromHeader;
        if (refreshToken == null) {
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"),
                    UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }

        if (refreshTokenService.existByToken(refreshToken)) {
            JwtResponse response = refreshTokenService.refreshToken(user, refreshToken);
            return ResponseEntity.ok(response);
        } else {
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"),
                    UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }
    }
}
