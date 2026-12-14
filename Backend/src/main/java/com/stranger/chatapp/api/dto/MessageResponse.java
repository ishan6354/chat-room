package com.stranger.chatapp.api.dto;

import com.stranger.chatapp.domain.enums.MemberRole;
import com.stranger.chatapp.domain.enums.MessageType;
import com.stranger.chatapp.domain.enums.ReceiptState;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID conversationId,
        UUID senderId,
        String clientMessageId,
        long sequenceNumber,
        MessageType type,
        String content,
        Instant createdAt,
        ReceiptState receiptState
) {
}
