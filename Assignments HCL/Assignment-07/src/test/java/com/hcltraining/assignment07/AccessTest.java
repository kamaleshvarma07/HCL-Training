package com.hcltraining.assignment07;

import java.time.Instant;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Exercise the real Spring Security filters and controllers without opening a network port.
@SpringBootTest
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
class AccessTest {
    private static final String STUDENT = UUID.randomUUID().toString();
    private static final String ADMIN = UUID.randomUUID().toString();

    // Generate fresh test credentials so no password has to be submitted.
    @DynamicPropertySource
    static void credentials(DynamicPropertyRegistry registry) {
        registry.add("STUDENT_PASSWORD", () -> STUDENT);
        registry.add("ADMIN_PASSWORD", () -> ADMIN);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JwtEncoder encoder;
    @Autowired JwtDecoder decoder;

    private ResultActions login(String user, String password) throws Exception {
        return mvc.perform(post("/login").contentType("application/json")
            .content(json.writeValueAsBytes(Map.of("username", user, "password", password))));
    }

    // Use a real login token for the role tests, including the server's expiry policy.
    private String token(String user, String password) throws Exception {
        var response = login(user, password).andExpect(status().isOk()).andReturn().getResponse();
        var value = json.readTree(response.getContentAsString()).get("access_token").asText();
        var jwt = decoder.decode(value);
        assertEquals(600, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
        return value;
    }

    @Test
    void studentAccess() throws Exception {
        var bearer = "Bearer " + token("student", STUDENT);
        mvc.perform(get("/student").header("Authorization", bearer))
            .andExpect(status().isOk()).andExpect(content().string("Student dashboard"));
        mvc.perform(get("/admin").header("Authorization", bearer)).andExpect(status().isForbidden());
    }

    @Test
    void adminAccess() throws Exception {
        var bearer = "Bearer " + token("admin", ADMIN);
        mvc.perform(get("/admin").header("Authorization", bearer))
            .andExpect(status().isOk()).andExpect(content().string("Admin dashboard"));
        mvc.perform(get("/student").header("Authorization", bearer)).andExpect(status().isForbidden());
    }

    @Test
    void invalidLogin() throws Exception {
        login("student", ADMIN).andExpect(status().isUnauthorized());
        login("unknown", STUDENT).andExpect(status().isUnauthorized());
        login("admin", " ").andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/student", "/admin"})
    void missingOrMalformedToken(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }

    @Test
    void changedSignature() throws Exception {
        String jwt = token("student", STUDENT);
        // Change the first signature character while keeping the claims intact.
        int i = jwt.lastIndexOf('.') + 1;
        String changed = jwt.substring(0, i) + (jwt.charAt(i) == 'A' ? 'B' : 'A') + jwt.substring(i + 1);
        mvc.perform(get("/student").header("Authorization", "Bearer " + changed))
            .andExpect(status().isUnauthorized());
    }

    // Sign these test claims correctly to isolate expiry and issuer validation.
    @ParameterizedTest
    @ValueSource(strings = {"expired", "now", "missing", "wrongIssuer"})
    void rejectedClaims(String scenario) throws Exception {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().subject("student").claim("roles", List.of("ROLE_STUDENT"))
            .issuer(scenario.equals("wrongIssuer") ? "other" : SecurityConfig.ISSUER)
            .issuedAt(now.minusSeconds(120));
        switch (scenario) {
            case "expired" -> claims.expiresAt(now.minusSeconds(1));
            case "now" -> claims.expiresAt(now);
            case "wrongIssuer" -> claims.expiresAt(now.plusSeconds(600));
            // The missing case deliberately leaves out the expiry claim.
        }
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var jwt = encoder.encode(JwtEncoderParameters.from(header, claims.build()));
        mvc.perform(get("/student").header("Authorization", "Bearer " + jwt.getTokenValue()))
            .andExpect(status().isUnauthorized());
    }
}
