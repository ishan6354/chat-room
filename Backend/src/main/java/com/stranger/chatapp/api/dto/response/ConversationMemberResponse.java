package com.stranger.chatapp.api.dto.response;

import com.stranger.chatapp.domain.enums.MemberRole;

import java.util.UUID;

public record ConversationMemberResponse (
        UUID conversationId,
        UUID userId,
        String displayName,
        MemberRole role,
        long lastReadSequence,
        Long hiddenAfterSequence
)
{
}
