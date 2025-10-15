package com.darum.gateway_service.config;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.darum.gateway_service.common.UserResponseMessage;
import com.darum.gateway_service.handler.ErrorResponse;
import com.darum.gateway_service.security.JWTUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RefreshScope
@Component
public class AuthGatewayFilterFactory extends AbstractGatewayFilterFactory<AuthGatewayFilterFactory.Config> {

    private static final Logger log = LoggerFactory.getLogger(AuthGatewayFilterFactory.class);
    private final JWTUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public AuthGatewayFilterFactory(JWTUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();
            if(path.contains("login") || path.contains("refresh")){
                return chain.filter(exchange);
            }

            HttpHeaders headers = exchange.getRequest().getHeaders();
            if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
                return unauthorized(exchange, UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("message"));
            }

            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange, UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("message"));
            }

            String token = authHeader.substring(7);
            try {
                jwtUtil.verify(token);
                return chain.filter(exchange);
            } catch (JWTVerificationException ex) {
                return unauthorized(exchange, UserResponseMessage.JWT_EXPIRY_ERROR.get("message"), UserResponseMessage.JWT_EXPIRY_ERROR.get("code"));
            } catch (Exception ex) {
                return unauthorized(exchange, UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("message"));
            }
        };
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message, String code) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED,
                message,
                code
        );
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.setStatusCode(HttpStatus.UNAUTHORIZED);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(error);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("Error serializing ErrorResponse: {}", e.getMessage());
            byte[] fallback = ("{\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(fallback);
            return response.writeWith(Mono.just(buffer));
        }
    }

    public static class Config {
    }
}
