package com.zingo.integrations.zingochat.domain.dtos;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class ChatDtos {

    public record SendMessageRequest(
            UUID conversationId,
            String senderPublicId,
            String content,
            String messageType
    ) {}

    public record SendFirstMessageRequest(
            UUID userPublicId,
            UUID shopOwnerPublicId,
            UUID senderPublicId,
            String content
    ) {}

    public record FirstMessageResponse(
            UUID conversationId,
            MessageResponse message
    ) {}

    public record MessageResponse(
            UUID messageId,
            UUID conversationId,
            String senderPublicId,
            String senderName,
            String content,
            String messageType,
            String fileUrl,
            Instant sentAt
    ) {}

    public record ConversationResponse(
            UUID conversationId,
            String userPublicId,
            String shopOwnerPublicId,
            Instant createdAt,
            MessageResponse lastMessage
    ) {}

    public record FileUploadResponse(
            String fileUrl,
            String fileName,
            String fileType,
            long fileSize
    ) {}

    public record CreateConversationRequest(
            @NotNull UUID userPublicId,
            @NotNull UUID shopOwnerPublicId
    ) {}
}