package com.hcltraining.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcltraining.api.exception.ApiAdvice;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Personal Expense & Budget Tracker", version = "v1"),
        security = @SecurityRequirement(name = "bearer"))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class ApiSecurity {
    @Bean
    JwtDecoder jwtDecoder(@Value("${pebt.jwt-secret}") String secret,
                          org.springframework.core.env.Environment environment,
                          @Value("${server.address:}") String address) {
        boolean localDev = List.of(environment.getActiveProfiles()).equals(List.of("dev"))
                && "127.0.0.1".equals(address);
        // Verify a short-lived token signed by a trusted issuer. Never accept an unsigned user ID.
        byte[] key = Base64.getDecoder().decode(secret);
        if (key.length < 32) throw new IllegalArgumentException("Use at least 32 random bytes for the JWT key.");
        var decoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key, "HmacSHA256")).build();
        OAuth2TokenValidator<Jwt> required = jwt ->
                (!jwt.hasClaim("localReview") || localDev) && jwt.getExpiresAt() != null && jwt.getSubject() != null && jwt.hasClaim("householdId")
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("pebt"), required));
        return decoder;
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, ObjectMapper mapper) throws Exception {
        // Bearer credentials travel in the Authorization header. No session cookie is used.
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                                "/actuator/health", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/**").authenticated()
                        .requestMatchers("/api/v1/**").hasAuthority("SCOPE_write")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(jwt -> { })
                        .authenticationEntryPoint((request, response, ex) -> unauthorized(response, mapper)))
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        (request, response, ex) -> unauthorized(response, mapper))
                        .accessDeniedHandler((request, response, ex) -> {
                            response.setStatus(403);
                            response.setContentType("application/problem+json");
                            mapper.writeValue(response.getOutputStream(), ApiAdvice.problem(
                                    HttpStatus.FORBIDDEN, "Write permission is required.", List.of()));
                        }))
                .build();
    }

    // Missing tokens are rejected before the request reaches the controller advice.
    private void unauthorized(HttpServletResponse response, ObjectMapper mapper) throws IOException {
        response.setStatus(401);
        response.setHeader("WWW-Authenticate", "Bearer");
        response.setContentType("application/problem+json");
        mapper.writeValue(response.getOutputStream(), ApiAdvice.problem(
                HttpStatus.UNAUTHORIZED, "A valid bearer token is required.", List.of()));
    }
}
