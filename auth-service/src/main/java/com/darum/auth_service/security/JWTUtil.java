package com.darum.auth_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.darum.auth_service.common.ApplicationProperties;
import com.darum.auth_service.common.CustomUserDetails;
import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.refresh.RefreshFailedException;
import com.darum.auth_service.refresh.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

import static com.auth0.jwt.algorithms.Algorithm.HMAC256;
import static java.util.Date.from;

@Service
@RequiredArgsConstructor
public class JWTUtil {
    private final ApplicationProperties applicationProperties;
    private final UserDetailsService userDetailsService;

    public String generateJwtToken(CustomUserDetails principal) {
        return JWT.create()
                .withSubject(principal.getUsername())
                .withClaim("user_id", principal.getId())
                .withExpiresAt(Date.from(Instant.now().plusSeconds(applicationProperties.getJwtValidity())))
                .withIssuer(applicationProperties.getAppName())
                .withIssuedAt(Date.from(Instant.now()))
                .withClaim("roles", principal.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .sign(HMAC256(applicationProperties.getAppKey().getBytes()));
    }

    public String generateJwtToken(RefreshToken refreshToken) throws RefreshFailedException {
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(refreshToken.getUser().getEmail());
            return JWT.create()
                    .withSubject(refreshToken.getUser().getEmail())
                    .withClaim("user_id", refreshToken.getUser().getPublicId().toString())
                    .withExpiresAt(Date.from(Instant.now().plusSeconds(applicationProperties.getJwtValidity())))
                    .withIssuer(applicationProperties.getAppName())
                    .withIssuedAt(from(Instant.now()))
                    .withClaim("roles", userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                    .sign(HMAC256(applicationProperties.getAppKey().getBytes()));
        } catch (JWTCreationException | IllegalArgumentException ex) {
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"), UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }
    }
}
