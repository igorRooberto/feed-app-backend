package com.igor.feed_api.shared.exception.handler;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ValidationHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new DummyController())
            .setControllerAdvice(new ValidationHandler())
            .build();

    @Test
    @DisplayName("Should return 400 with field details when request body is invalid")
    void shouldReturnBadRequestWhenBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/dummy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.pathURI").value("/dummy"))
                .andExpect(jsonPath("$.message").value("Validation failed for one or more fields"))
                .andExpect(jsonPath("$.details[0].field").value("name"));
    }

    @Test
    @DisplayName("Should return 400 with parameter details when request parameter is invalid")
    void shouldReturnBadRequestWhenParameterIsInvalid() throws Exception {
        mockMvc.perform(get("/dummy").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed for one or more request parameters"))
                .andExpect(jsonPath("$.details[0].field").value("page"));
    }

    @Test
    @DisplayName("Should return 400 when JSON is malformed")
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/dummy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed JSON request or invalid field format"));
    }

    @Test
    @DisplayName("Should return 400 when parameter type does not match")
    void shouldReturnBadRequestWhenParameterTypeMismatches() throws Exception {
        mockMvc.perform(get("/dummy").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Parameter 'page' has an invalid value type, Expected Type: Integer"));
    }

    @Test
    @DisplayName("Should return 400 when required parameter is missing")
    void shouldReturnBadRequestWhenParameterIsMissing() throws Exception {
        mockMvc.perform(get("/dummy"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Required parameter 'page' is missing"));
    }

    @RestController
    static class DummyController {

        record Body(@NotBlank String name) {}

        @PostMapping("/dummy")
        void post(@Valid @RequestBody Body body) {}

        @GetMapping("/dummy")
        void get(@RequestParam @Min(1) Integer page) {}
    }
}