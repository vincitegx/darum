package com.darum.gateway_service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.darum.gateway_service.common.ApplicationProperties;
import org.springframework.stereotype.Component;

@Component
public class JWTUtil {
    private final JWTVerifier verifier;

    public JWTUtil(ApplicationProperties applicationProperties) {
        Algorithm algorithm = Algorithm.HMAC256(applicationProperties.getAppKey());
        this.verifier = JWT.require(algorithm).withIssuer(applicationProperties.getAppName()).build();
    }

    public void verify(String token) {
        verifier.verify(token);
    }

}
