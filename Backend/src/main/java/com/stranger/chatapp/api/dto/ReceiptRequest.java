package com.stranger.chatapp.api.dto;

import com.stranger.chatapp.domain.enums.ReceiptType;
import jakarta.validation.constraints.NotNull;

public record ReceiptRequest(
        @NotNull ReceiptType type
) {
}
