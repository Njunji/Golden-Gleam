package com.zingo.integrations.zingochat.domain.repository;

import com.zingo.integrations.zingochat.domain.entity.ChatMessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, UUID> {

    // Paginated message history for a conversation
    Page<ChatMessageEntity> findByConversationIdOrderBySentAtDesc(
            UUID conversationId, Pageable pageable);

    // Latest message in a conversation
    Optional<ChatMessageEntity> findTopByConversationIdOrderBySentAtDesc(UUID conversationId);

    // Mark all messages in a conversation as read for a recipient
    @Modifying
    @Query("""
        UPDATE ChatMessageEntity m SET m.readAt = CURRENT_TIMESTAMP
        WHERE m.conversationId = :conversationId
        AND m.senderPublicId != :readerPublicId
        AND m.readAt IS NULL
    """)
    void markAllAsRead(@Param("conversationId") UUID conversationId,
                       @Param("readerPublicId") UUID readerPublicId);

    // Unread count for a conversation
    @Query("""
        SELECT COUNT(m) FROM ChatMessageEntity m
        WHERE m.conversationId = :conversationId
        AND m.senderPublicId != :readerPublicId
        AND m.readAt IS NULL
    """)
    long countUnread(@Param("conversationId") UUID conversationId,
                     @Param("readerPublicId") UUID readerPublicId);
}