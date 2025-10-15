package com.darum.employee_service.config;

import com.darum.employee_service.auth.TokenExpiryException;
import com.darum.employee_service.common.UserResponseMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        RestTemplate restTemplate = builder
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofSeconds(10))
                .build();
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();
        interceptors.add(jwtPropagationInterceptor());
        restTemplate.setInterceptors(interceptors);

        return restTemplate;
    }

    private ClientHttpRequestInterceptor jwtPropagationInterceptor() {
        return (request, body, execution) -> {
            try {
                var auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
                    request.getHeaders().setBearerAuth(jwt.getTokenValue());
                }
            } catch (Exception e) {
                log.warn("Could not propagate JWT to outgoing request: {}", e.getMessage());
                throw new TokenExpiryException(UserResponseMessage.JWT_EXPIRY_ERROR.get("message"), UserResponseMessage.JWT_EXPIRY_ERROR.get("code"));
            }
            return execution.execute(request, body);
        };
    }
}

