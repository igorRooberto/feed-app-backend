package com.igor.feed_api.shared.exception.handler;

import com.igor.feed_api.shared.exception.custom.AccessDeniedException;
import com.igor.feed_api.shared.exception.custom.UnauthorizedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new DummyController())
            .setControllerAdvice(new SecurityHandler())
            .build();

    @Test
    @DisplayName("Should return 403 when access is denied")
    void shouldReturnForbiddenWhenAccessIsDenied() throws Exception {
        mockMvc.perform(get("/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.pathURI").value("/forbidden"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    @DisplayName("Should return 401 when user is unauthorized")
    void shouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/unauthorized"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.pathURI").value("/unauthorized"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @RestController
    static class DummyController {

        @GetMapping("/forbidden")
        void forbidden() {
            throw new AccessDeniedException("Access denied");
        }

        @GetMapping("/unauthorized")
        void unauthorized() {
            throw new UnauthorizedException("Invalid credentials");
        }
    }
}