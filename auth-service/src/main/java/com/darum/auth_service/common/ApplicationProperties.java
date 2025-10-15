package com.darum.auth_service.common;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public final class ApplicationProperties {
    @Value("${jwt.expiry.seconds}")
    private Long jwtValidity;

    @Value("${refresh.token.expiry.seconds}")
    private Long refreshTokenValidity;

    @Value("${refresh.token.cookie}")
    private String refreshTokenCookie;

    @Value("${app.url}")
    private String appUrl;

    @Value("${app.key}")
    private String appKey;

    @Value("${app.name}")
    private String appName;
}
