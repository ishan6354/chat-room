package com.stranger.chatapp.service;

import com.stranger.chatapp.domain.ConversationMember;
import com.stranger.chatapp.exception.ForbiddenException;
import com.stranger.chatapp.repository.ConversationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class MembershipService {
    private final ConversationMemberRepository repository;

    public ConversationMember requireMember(UUID conversationId, UUID userId) {
        return repository.findByConversationIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not member of this conversation"));
    }

    public ConversationMember requireManager(UUID conversationId, UUID userId) {
        var member = requireMember(conversationId, userId);

        if (!member.getRole().canManageMembers()) {
            throw new ForbiddenException("This action requires owner or admin role");
        }

        return member;
    }
}
