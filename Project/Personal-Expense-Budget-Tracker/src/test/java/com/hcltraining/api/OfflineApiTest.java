package com.hcltraining.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.AbstractDataSource;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import jakarta.persistence.EntityManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.net.URI;
import java.net.http.*;
import java.util.Base64;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;

// Build real Hibernate metadata and Spring Data proxies, with no live or substitute database.
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect",
        "spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false",
        "management.health.db.enabled=false"
})
class OfflineApiTest {
    @DynamicPropertySource
    static void offlineKey(DynamicPropertyRegistry registry) {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        registry.add("pebt.jwt-secret", () -> Base64.getEncoder().encodeToString(bytes));
    }

    @Test
    void reviewScopesControlAccessBeforeSql(@Autowired org.springframework.core.env.Environment env) throws Exception {
        checkPost(env, "read", 403);
        // Empty DTO reaches validation only when the write scope passes the filter.
        checkPost(env, "read write", 400);
    }

    private void checkPost(org.springframework.core.env.Environment env, String scope, int expected) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(env.getRequiredProperty("pebt.jwt-secret"));
        var claims = new com.nimbusds.jwt.JWTClaimsSet.Builder().issuer("pebt").subject("7")
                .claim("householdId", 3).claim("scope", scope).claim("localReview", true)
                .expirationTime(java.util.Date.from(java.time.Instant.now().plusSeconds(60))).build();
        var token = new com.nimbusds.jwt.SignedJWT(
                new com.nimbusds.jose.JWSHeader(com.nimbusds.jose.JWSAlgorithm.HS256), claims);
        token.sign(new com.nimbusds.jose.crypto.MACSigner(bytes));
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/v1/accounts"))
                .header("Authorization", "Bearer " + token.serialize())
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString("{}")).build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(expected);
        assertThat(response.body()).contains("errors");
    }

    @LocalServerPort int port;

    private HttpResponse<String> get(String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void servesSwaggerAndAllFourResources() throws Exception {
        var ui = get("/swagger-ui/index.html");
        assertThat(ui.statusCode()).isEqualTo(200);
        assertThat(ui.body()).contains("Swagger UI");
        assertThat(get("/swagger-ui/swagger-ui-bundle.js").statusCode()).isEqualTo(200);
        assertThat(get("/v3/api-docs/swagger-config").statusCode()).isEqualTo(200);
        var response = get("/v3/api-docs");
        assertThat(response.statusCode()).isEqualTo(200);
        var spec = new ObjectMapper().readTree(response.body());
        var paths = spec.path("paths");
        assertThat(paths.size()).isEqualTo(8);
        for (String resource : new String[]{"accounts", "categories", "transactions", "budgets"}) {
            String url = "/api/v1/" + resource;
            var collection = paths.path(url);
            var item = paths.path(url + "/{id}");
            assertThat(collection.has("get") && collection.has("post")).isTrue();
            assertThat(item.has("get") && item.has("put") && item.has("delete")).isTrue();
            assertThat(collection.at("/post/requestBody/content").size()).isPositive();
            assertThat(collection.at("/post/responses/201/content").size()).isPositive();
            assertThat(item.at("/delete/responses").has("204")).isTrue();
        }
        assertThat(spec.at("/components/securitySchemes/bearer/scheme").asText()).isEqualTo("bearer");
    }

    @Test
    @EnabledIfSystemProperty(named = "pebt.browser", matches = ".+")
    void rendersTwentyOperationsInChrome() throws Exception {
        // An isolated browser profile keeps this check independent of personal tabs and cookies.
        var dir = Files.createTempDirectory(Path.of("target").toAbsolutePath(), "swagger-check-");
        var html = dir.resolve("swagger.html");
        var browser = new ProcessBuilder(System.getProperty("pebt.browser"),
                "--headless", "--disable-background-networking", "--disable-sync", "--no-first-run",
                "--user-data-dir=" + dir.resolve("profile"), "--virtual-time-budget=10000", "--dump-dom",
                "http://127.0.0.1:" + port + "/swagger-ui/index.html")
                .redirectOutput(html.toFile()).redirectError(dir.resolve("chrome.log").toFile()).start();
        try {
            assertThat(browser.waitFor(60, TimeUnit.SECONDS)).isTrue();
            assertThat(browser.exitValue()).isZero();
            var dom = Files.readString(html);
            assertThat(dom).contains("Personal Expense &amp; Budget Tracker", "/api/v1/transactions");
            assertThat(dom.split("class=\"opblock opblock-", -1).length - 1).isEqualTo(20);
        } finally {
            if (browser.isAlive()) browser.destroy();
        }
    }

    @Test
    void missingCredentialsAreRejectedBeforeAnySql() throws Exception {
        var response = get("/api/v1/accounts");
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.body()).contains("errors").doesNotContain("Exception");
    }

    @TestConfiguration
    static class NoDatabase {
        @Bean
        DataSource blockedDataSource() {
            return new AbstractDataSource() {
                public Connection getConnection() { throw new AssertionError("Offline test attempted JDBC"); }
                public Connection getConnection(String user, String password) { return getConnection(); }
            };
        }
    }

    @Test
    void registersAllTables(@Autowired EntityManagerFactory factory) {
        assertThat(factory.getMetamodel().getEntities()).hasSize(11);
    }
}
