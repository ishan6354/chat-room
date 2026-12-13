package com.stranger.chatapp.api.dto;

import com.stranger.chatapp.domain.enums.MemberRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddMemberRequest(
        @NotNull UUID userId,
        @NotNull MemberRole role
) {
}