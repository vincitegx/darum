package com.darum.employee_service.config;

import com.darum.employee_service.employee.EmployeeRepository;
import com.darum.employee_service.employee.EmployeeSecurity;
import com.darum.employee_service.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static org.mockito.Mockito.mock;

@TestConfiguration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class TestSecurityConfig {

    @Bean
    @Primary
    public TestRestTemplate testRestTemplate() {
        return new TestRestTemplate();
    }

    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/employees/**").authenticated()
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(testJwtAuthenticationConverter()))
                );

        return http.build();
    }

    @Bean
    @Primary
    public Converter<Jwt, AbstractAuthenticationToken> testJwtAuthenticationConverter() {
        return jwt -> {
            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles == null) {
                roles = List.of("ROLE_ADMIN");
            }

            Collection<GrantedAuthority> authorities = roles.stream()
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                    jwt.getClaimAsString("user_id") != null ? jwt.getClaimAsString("user_id") : "test-user-id",
                    jwt.getSubject() != null ? jwt.getSubject() : "test@example.com",
                    authorities
            );

            JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, authorities);
            authentication.setDetails(authenticatedUser);
            return authentication;
        };
    }

    @Bean
    @Primary
    public JwtDecoder testJwtDecoder() {
        return token -> Jwt.withTokenValue("mock-token")
                .header("alg", "HS256")
                .claim("sub", "test-user")
                .claim("user_id", "test-user-id")
                .claim("roles", List.of("ROLE_ADMIN"))
                .build();
    }

    @Bean
    @Primary
    @Qualifier("employeeSecurity")
    public EmployeeSecurity employeeSecurity() {
        return new EmployeeSecurity(mock(EmployeeRepository.class));
    }
}
