package demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.*;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class StockTest {
    @Autowired MockMvc mvc;
    @MockitoSpyBean StockService stock;

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 51, 100})
    void checksStock(int quantity) throws Exception {
        mvc.perform(get("/stock").param("quantity", String.valueOf(quantity)))
            .andExpect(status().isOk())
            .andExpect(content().string(String.valueOf(quantity <= 50)));
        assertThat(MDC.get("requestId")).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "101", "bad"})
    void rejectsInvalid(String value, CapturedOutput output) throws Exception {
        checkLog(value, 400, "WARN", "Invalid stock quantity", output);
    }

    @Test
    void hidesFailure(CapturedOutput output) throws Exception {
        doThrow(new IllegalStateException("privateMarker")).when(stock).available(2);
        checkLog("2", 500, "ERROR", "Stock lookup failed", output);
    }

    private void checkLog(String value, int code, String level, String event,
                          CapturedOutput output) throws Exception {
        var response = mvc.perform(get("/stock").param("quantity", value)
                .param("password", "formMarker").header("Authorization", "headerMarker")
                .header("X-Request-ID", "callerMarker"))
            .andExpect(status().is(code)).andReturn().getResponse();
        String id = response.getHeader("X-Request-ID");
        assertThat(id).matches("[a-f0-9-]{36}");
        assertThat(output.getAll()).contains(level + " requestId=" + id + " demo.StockController - " + event)
            .doesNotContain("privateMarker", "formMarker", "headerMarker", "callerMarker");
        assertThat(MDC.get("requestId")).isNull();
    }
}
