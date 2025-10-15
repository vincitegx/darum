package com.darum.employee_service.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = Optional.ofNullable(jwt.getClaimAsStringList("roles"))
                .orElse(Collections.emptyList())
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        String username = jwt.getSubject();
        String userId = jwt.getClaimAsString("user_id");

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(userId, username, authorities);
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, authorities, username);
        authentication.setDetails(authenticatedUser);
        return authentication;
    }
}
