package com.igor.feed_api.shared.exception.handler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new DummyController())
            .setControllerAdvice(new GlobalHandler())
            .build();

    @Test
    @DisplayName("Should return 404 when endpoint does not exist")
    void shouldReturnNotFoundWhenEndpointIsInvalid() throws Exception {
        mockMvc.perform(get("/invalid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("The requested endpoint does not exist"))
                .andExpect(jsonPath("$.pathURI").value("/invalid"));
    }

    @Test
    @DisplayName("Should return 405 when HTTP method is not supported")
    void shouldReturnMethodNotAllowedWhenMethodIsNotSupported() throws Exception {
        mockMvc.perform(delete("/dummy"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.message").value("HTTP method 'DELETE' is not supported for this endpoint"))
                .andExpect(jsonPath("$.pathURI").value("/dummy"));
    }

    @Test
    @DisplayName("Should return 415 when content type is not supported")
    void shouldReturnUnsupportedMediaTypeWhenContentTypeIsInvalid() throws Exception {
        mockMvc.perform(post("/dummy")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.error").value("UNSUPPORTED_MEDIA_TYPE"))
                .andExpect(jsonPath("$.message").value(("Content type 'text/plain' is not supported")))
                .andExpect(jsonPath("$.pathURI").value("/dummy"));
    }

    @Test
    @DisplayName("Should return 500 without leaking exception details")
    void shouldReturnInternalServerErrorWhenUnexpectedExceptionOccurs() throws Exception {
        mockMvc.perform(get("/error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected internal server error occurred"))
                .andExpect(jsonPath("$.pathURI").value("/error"));
    }

    @RestController
    static class DummyController {

        record Body(String name) {}

        @PostMapping("/dummy")
        void post(@RequestBody Body body) {}

        @GetMapping("/invalid")
        void invalid() throws NoResourceFoundException {
            throw new NoResourceFoundException(HttpMethod.GET, "/invalid", "/invalid");
        }

        @GetMapping("/error")
        void error() {
            throw new RuntimeException("sensitive detail");
        }
    }
}