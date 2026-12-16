package com.hcltraining.bootlab;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import org.skyscreamer.jsonassert.JSONAssert;

class BootLabTest {
    @ParameterizedTest
    @CsvSource({
            "dev, Development preview, 5, true",
            "prod, Welcome, 20, false"
    })
    void exposesOnlyPublicSettingsAndHealth(String profile, String banner, int size,
                                             boolean tips) throws Exception {
        try (var context = new SpringApplicationBuilder(BootLabApplication.class)
                .run("--spring.profiles.active=" + profile, "--server.port=0")) {
            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            String base = "http://127.0.0.1:" + port + "/actuator/";
            var client = new TestRestTemplate();

            var health = client.getForEntity(base + "health", String.class);
            assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
            JSONAssert.assertEquals("{\"status\":\"UP\"}", health.getBody(), true);

            var info = client.getForEntity(base + "info", String.class);
            assertThat(info.getStatusCode()).isEqualTo(HttpStatus.OK);
            String expected = """
                    {"lab":{"banner":"%s","pageSize":%d,"showTips":%b}}
                    """.formatted(banner, size, tips);
            JSONAssert.assertEquals(expected, info.getBody(), true);

            for (String path : new String[]{"env", "configprops", "conditions"}) {
                assertThat(client.getForEntity(base + path, String.class).getStatusCode())
                        .as(path).isEqualTo(HttpStatus.NOT_FOUND);
            }
        }
    }
}
