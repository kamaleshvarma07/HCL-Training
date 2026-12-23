package com.hcltraining.member;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MemberApiTest {
    private static final String URL = "/api/members";
    @Autowired MockMvc mvc;
    @Autowired MemberRepository repository;

    @BeforeEach
    void reset() {
        repository.deleteAll();
    }

    private String body(String name, String email) {
        return """
                {"name":"%s","email":"%s"}
                """.formatted(name, email);
    }

    @Test
    void createReadReplaceDelete() throws Exception {
        String location = mvc.perform(post(URL).contentType("application/json").content(body("Sam", "sam@example.org")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getHeader("Location");
        assertNotNull(location);
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Sam"));
        mvc.perform(put(location).contentType("application/json").content(body("Lee", "lee@example.org")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Lee"));
        mvc.perform(delete(location)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void blankAndMissingFields() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.length()").value(2));
        assertEquals(0, repository.count());
    }

    @Test
    void malformedEmail() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(body("Sam", "invalid")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    @Test
    void columnLimits() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(body("a".repeat(256), "s@example.org")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void invalidReplacementLeavesRecordUnchanged() throws Exception {
        Long id = repository.save(new Member("Sam", "sam@example.org")).getId();
        mvc.perform(put(URL + "/" + id).contentType("application/json").content(body("", "invalid")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.length()").value(2));
        assertEquals("Sam", repository.findById(id).orElseThrow().getName());
    }

    @Test
    void duplicateCreateAndUpdateReturnConflict() throws Exception {
        repository.save(new Member("Sam", "sam@example.org"));
        Long id = repository.save(new Member("Lee", "lee@example.org")).getId();
        String duplicate = body("Changed", "sam@example.org");
        mvc.perform(post(URL).contentType("application/json").content(duplicate)).andExpect(status().isConflict());
        mvc.perform(put(URL + "/" + id).contentType("application/json").content(duplicate))
                .andExpect(status().isConflict());
        assertEquals(2, repository.count());
        assertEquals("Lee", repository.findById(id).orElseThrow().getName());
    }

    @Test
    void boundedPagesInIdOrder() throws Exception {
        repository.save(new Member("Sam", "sam@example.org"));
        repository.save(new Member("Lee", "lee@example.org"));
        mvc.perform(get(URL + "?page=1&size=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].name").value("Lee"));
        for (String query : new String[]{"?page=-1", "?size=0", "?size=101"}) {
            mvc.perform(get(URL + query)).andExpect(status().isBadRequest());
        }
    }
}
