package com.amazingbooks.gateway.security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableReactiveMethodSecurity
public class GatewaySecurityConfig {

    /**
     * This project uses a symmetric signing key (JwtAccessTokenConverter#setSigningKey) in auth-server.
     * In production, prefer a real IdP with JWKs and set spring.security.oauth2.resourceserver.jwt.jwk-set-uri.
     */
    @Bean
    public ReactiveJwtDecoder jwtDecoder(
            @Value("${app.security.jwt.signing-key:amazing-books-signing-key-2025-secure-32bytes}") String signingKey
    ) {
        SecretKey key = new SecretKeySpec(signingKey.getBytes(), "HmacSHA256");
        return NimbusReactiveJwtDecoder.withSecretKey(key).build();
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        http.csrf(ServerHttpSecurity.CsrfSpec::disable);

        return http
                .authorizeExchange(ex -> ex
                        // Pre-flight
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public/infra endpoints
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/fallback/**").permitAll()

                        // If you later expose auth-server via gateway, keep this open
                        .pathMatchers("/auth/**").permitAll()

                        // Everything else must be authenticated
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt())
                .build();
    }
}
