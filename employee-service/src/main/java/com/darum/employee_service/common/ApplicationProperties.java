package com.darum.employee_service.common;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public final class ApplicationProperties {
    @Value("${app.url}")
    private String appUrl;

    @Value("${app.key}")
    private String appKey;

    @Value("${app.name}")
    private String appName;

    @Value("${auth.service.base-url}")
    private String authServiceBaseUrl;
}

