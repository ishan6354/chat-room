package com.stranger.chatapp.api.dto;

import com.stranger.chatapp.domain.enums.ReceiptState;

import java.time.Instant;
import java.util.UUID;

public record ReceiptResponse(
        UUID messageId,
        UUID userId,
        Instant deliveredAt,
        Instant readAt,
        ReceiptState receiptState
) {
}
