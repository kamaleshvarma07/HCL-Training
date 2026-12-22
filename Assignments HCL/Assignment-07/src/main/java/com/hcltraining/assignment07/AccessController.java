package com.hcltraining.assignment07;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

// Spring maps these methods to HTTP routes and serializes their return values as responses.
@RestController
public class AccessController {
    private final AuthenticationManager manager;
    private final JwtEncoder encoder;

    public AccessController(AuthenticationManager manager, JwtEncoder encoder) {
        this.manager = manager;
        this.encoder = encoder;
    }

    // The client supplies credentials only. Roles come from the verified account.
    record Login(String username, String password) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Login input) {
        if (input.username() == null || input.username().isBlank()
                || input.password() == null || input.password().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Authentication user;
        try {
            // Authentication answers "Who are you?" before we issue any token.
            user = manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                input.username(), input.password()));
        } catch (AuthenticationException rejected) {
            // Give the same response for an unknown user and a wrong password.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Give the signed proof of identity a ten-minute lifetime. Never include the password.
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(user.getName())
            .issuedAt(now).expiresAt(now.plusSeconds(600))
            .claim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
            .build();
        // Signing lets the decoder detect changes to the claims on later requests.
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = encoder.encode(JwtEncoderParameters.from(header, claims));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Map.of("access_token", token.getTokenValue()));
    }

    // Authorization happens in SecurityConfig before either protected method runs.
    @GetMapping("/student")
    public String student() {
        return "Student dashboard";
    }

    @GetMapping("/admin")
    public String admin() {
        return "Admin dashboard";
    }
}
