package com.igor.feed_api.shared.exception.response;

import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record ErrorResponse(

        Instant timestamp,
        int status,
        String error,
        String message,
        String pathURI,
        List<FieldErrorResponse> details
) {
}
