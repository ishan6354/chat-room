package com.stranger.chatapp.api.dto.response;

public record FieldViolation(
        String field,
        String message
) {
}
