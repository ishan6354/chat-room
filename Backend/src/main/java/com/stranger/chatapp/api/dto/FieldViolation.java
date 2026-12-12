package com.stranger.chatapp.api.dto;

public record FieldViolation(
        String field,
        String message
) {
}
