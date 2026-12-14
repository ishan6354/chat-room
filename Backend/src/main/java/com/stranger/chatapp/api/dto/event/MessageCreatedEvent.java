package com.stranger.chatapp.api.dto.event;


import com.stranger.chatapp.api.dto.response.MessageResponse;

import java.util.List;
import java.util.UUID;

public record MessageCreatedEvent(
        MessageResponse message,
        List<UUID> recipientIds
) {
}
