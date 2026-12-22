package com.hcltraining.assignment07;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

// Spring calls the @Bean methods to build and share the security components.
@Configuration
public class SecurityConfig {
    static final String ISSUER = "assignment-07";

    // Load only test passwords from the environment. The in-memory accounts store BCrypt hashes.
    @Bean
    AuthenticationManager authenticationManager(@Value("${STUDENT_PASSWORD}") String student,
                                                @Value("${ADMIN_PASSWORD}") String admin) {
        if (student.isBlank() || admin.isBlank() || student.equals(admin)) {
            throw new IllegalArgumentException("Choose distinct, nonblank test passwords");
        }
        var encoder = new BCryptPasswordEncoder();
        var users = new InMemoryUserDetailsManager(
            User.withUsername("student").password(encoder.encode(student)).roles("STUDENT").build(),
            User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build());
        // The login controller asks this provider to compare the password with the stored hash.
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    // A fresh signing key on every start keeps secrets out of source control.
    // Restarting the training server also invalidates all previous tokens.
    @Bean
    SecretKey signingKey() throws NoSuchAlgorithmException {
        var generator = KeyGenerator.getInstance("HmacSHA256");
        generator.init(256);
        return generator.generateKey();
    }

    @Bean
    JwtEncoder encoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    // Verify the HS256 signature before trusting claims. Require our issuer and a future expiry.
    @Bean
    JwtDecoder decoder(SecretKey key) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> expiry = jwt ->
            jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(java.time.Instant.now())
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
            new JwtIssuerValidator(ISSUER), new JwtTimestampValidator(Duration.ZERO), expiry));
        return decoder;
    }

    // Spring runs this filter chain before requests reach the controller.
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        // The signed roles already contain ROLE_, so avoid adding a second prefix.
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("");
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);

        // This API accepts bearer headers only. It uses no login cookies or saved sessions.
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Anyone can attempt login. Each protected URL requires its own role.
                .requestMatchers(HttpMethod.POST, "/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/student").hasRole("STUDENT")
                .requestMatchers(HttpMethod.GET, "/admin").hasRole("ADMIN")
                .anyRequest().denyAll())
            // The resource server reads the bearer token and uses our decoder and role converter.
            .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
            .build();
    }
}
