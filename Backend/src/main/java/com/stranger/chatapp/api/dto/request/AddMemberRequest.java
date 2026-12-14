package com.stranger.chatapp.api.dto.request;

import com.stranger.chatapp.domain.enums.MemberRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddMemberRequest(
        @NotNull UUID userId,
        @NotNull MemberRole role
) {
}