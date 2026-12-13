package com.stranger.chatapp.repository;

import com.stranger.chatapp.domain.Conversation;
import com.stranger.chatapp.domain.enums.ConversationType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {



// Find a conversation of the requested type (DIRECT).
// Join it with its membership records to identify its members.
// Keep only membership records belonging to the requested users.
// Group the matching records by conversation.
// Return conversations where both requested users are found.
    @Query("""
       SELECT c FROM Conversation c
           JOIN ConversationMember cm
               ON cm.conversationId = c.id
                   WHERE c.type = :type
                       AND cm.userId IN :memberIds
                           GROUP BY c.id
                               HAVING COUNT(DISTINCT cm.userId) = 2
   """)
    Optional<Conversation> findExistingDirectConversation(
            @Param("type") ConversationType type,
            @Param("memberIds") Set<UUID> memberIds
    );
// Find conversations and their membership records.
// Match only records belonging to the requested user.
// Sort conversations by the date the user joined.
// Newest joined conversations appear first.
    @Query("""
        SELECT c from Conversation c
                JOIN ConversationMember cm
                    ON cm.conversationId = c.id
                        WHERE cm.userId = :userId
                            ORDER BY cm.joinedAt DESC
        """)
    List<Conversation> findAllForUser(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Conversation c where c.id = :id")
    Optional<Conversation> findByIdForUpdate(@Param("id") UUID id);
}
