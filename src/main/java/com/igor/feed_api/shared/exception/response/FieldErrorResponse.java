package com.igor.feed_api.shared.exception.response;

public record FieldErrorResponse(

        String field,
        String message
) {
}
