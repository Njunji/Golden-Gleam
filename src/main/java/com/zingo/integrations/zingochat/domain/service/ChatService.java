package com.zingo.integrations.zingochat.domain.service;

import com.zingo.integrations.zingochat.domain.dtos.ChatDtos;
import com.zingo.integrations.zingochat.domain.entity.ChatConversationEntity;
import com.zingo.integrations.zingochat.domain.entity.ChatMessageEntity;
import com.zingo.integrations.zingochat.domain.repository.ChatConversationRepository;
import com.zingo.integrations.zingochat.domain.repository.ChatMessageRepository;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // File storage path — replace with S3/Cloudinary in production
    private static final String UPLOAD_DIR = "uploads/chat/";

    public ChatService(ChatConversationRepository conversationRepository,
                       ChatMessageRepository messageRepository,
                       SimpMessagingTemplate messagingTemplate) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // ==================== CONVERSATION ====================

    public ApiResponse<ChatDtos.ConversationResponse> getOrCreateConversation(
            UUID userPublicId, UUID shopOwnerPublicId) {

        ChatConversationEntity conversation = conversationRepository
                .findByUserPublicIdAndShopOwnerPublicId(userPublicId, shopOwnerPublicId)
                .orElseGet(() -> {
                    ChatConversationEntity newConv = new ChatConversationEntity(
                            userPublicId, shopOwnerPublicId);
                    return conversationRepository.save(newConv);
                });

        return ApiResponse.ok("Conversation ready", toConversationResponse(conversation));
    }

    public ApiResponse<List<ChatDtos.ConversationResponse>> getUserConversations(UUID userPublicId) {
        List<ChatDtos.ConversationResponse> conversations = conversationRepository
                .findByUserPublicIdOrderByLastMessageAtDesc(userPublicId)
                .stream()
                .map(this::toConversationResponse)
                .toList();

        return ApiResponse.ok("Conversations fetched", conversations);
    }

    public ApiResponse<List<ChatDtos.ConversationResponse>> getShopOwnerConversations(UUID shopOwnerPublicId) {
        List<ChatDtos.ConversationResponse> conversations = conversationRepository
                .findByShopOwnerPublicIdOrderByLastMessageAtDesc(shopOwnerPublicId)
                .stream()
                .map(this::toConversationResponse)
                .toList();

        return ApiResponse.ok("Conversations fetched", conversations);
    }

    // ==================== MESSAGES ====================

    public ApiResponse<ChatDtos.MessageResponse> sendTextMessage(
            ChatDtos.SendMessageRequest request) {

        ChatConversationEntity conversation = conversationRepository
                .findById(request.conversationId())
                .orElse(null);

        if (conversation == null) {
            return ApiResponse.error("Conversation not found");
        }

        ChatMessageEntity message = new ChatMessageEntity(
                request.conversationId(),
                UUID.fromString(request.senderPublicId()),
                request.content(),
                ChatMessageEntity.MessageType.TEXT,
                null, null, null
        );

        messageRepository.save(message);
        conversation.updateLastMessageAt();
        conversationRepository.save(conversation);

        ChatDtos.MessageResponse response = toMessageResponse(message);

        // Broadcast to all subscribers of this conversation
        messagingTemplate.convertAndSend(
                "/topic/conversation/" + request.conversationId(), response);

        log.info("Message sent in conversation: {}", request.conversationId());

        return ApiResponse.ok("Message sent", response);
    }

    public ApiResponse<ChatDtos.FileUploadResponse> uploadFile(
            UUID conversationId, UUID senderPublicId, MultipartFile file) {

        if (file.isEmpty()) {
            return ApiResponse.error("File is empty");
        }

        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            return ApiResponse.error("File size exceeds 10MB limit");
        }

        ChatConversationEntity conversation = conversationRepository
                .findById(conversationId)
                .orElse(null);

        if (conversation == null) {
            return ApiResponse.error("Conversation not found");
        }

        try {
            // Determine message type
            String contentType = file.getContentType();
            ChatMessageEntity.MessageType messageType = contentType != null
                    && contentType.startsWith("image/")
                    ? ChatMessageEntity.MessageType.IMAGE
                    : ChatMessageEntity.MessageType.FILE;

            // Save file locally — replace with S3/Cloudinary for production
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, file.getBytes());

            String fileUrl = "/chat/files/" + fileName;

            // Save message
            ChatMessageEntity message = new ChatMessageEntity(
                    conversationId, senderPublicId,
                    file.getOriginalFilename(),
                    messageType,
                    fileUrl,
                    file.getOriginalFilename(),
                    file.getSize()
            );

            messageRepository.save(message);
            conversation.updateLastMessageAt();
            conversationRepository.save(conversation);

            // Broadcast file message to conversation subscribers
            messagingTemplate.convertAndSend(
                    "/topic/conversation/" + conversationId,
                    toMessageResponse(message));

            return ApiResponse.ok("File uploaded",
                    new ChatDtos.FileUploadResponse(
                            fileUrl,
                            file.getOriginalFilename(),
                            contentType,
                            file.getSize()
                    ));

        } catch (IOException e) {
            log.error("Failed to upload file: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to upload file. Please try again.");
        }
    }

    public ApiResponse<Page<ChatDtos.MessageResponse>> getMessages(
            UUID conversationId, int page, int size) {

        Page<ChatDtos.MessageResponse> messages = messageRepository
                .findByConversationIdOrderBySentAtDesc(
                        conversationId, PageRequest.of(page, size))
                .map(this::toMessageResponse);

        return ApiResponse.ok("Messages fetched", messages);
    }

    public ApiResponse<Void> markAsRead(UUID conversationId, UUID readerPublicId) {
        messageRepository.markAllAsRead(conversationId, readerPublicId);
        return ApiResponse.ok("Messages marked as read");
    }

    public ApiResponse<Long> getUnreadCount(UUID conversationId, UUID readerPublicId) {
        long count = messageRepository.countUnread(conversationId, readerPublicId);
        return ApiResponse.ok("Unread count fetched", count);
    }

    // ==================== HELPERS ====================

    private ChatDtos.ConversationResponse toConversationResponse(ChatConversationEntity c) {
        ChatDtos.MessageResponse lastMessage = messageRepository
                .findTopByConversationIdOrderBySentAtDesc(c.getId())
                .map(this::toMessageResponse)
                .orElse(null);

        return new ChatDtos.ConversationResponse(
                c.getId(),
                c.getUserPublicId().toString(),
                c.getShopOwnerPublicId().toString(),
                c.getCreatedAt(),
                lastMessage
        );
    }

    private ChatDtos.MessageResponse toMessageResponse(ChatMessageEntity m) {
        return new ChatDtos.MessageResponse(
                m.getId(),
                m.getConversationId(),
                m.getSenderPublicId().toString(),
                null,
                m.getContent(),
                m.getMessageType().name(),
                m.getFileUrl(),
                m.getSentAt()
        );
    }

    public ApiResponse<ChatDtos.FirstMessageResponse> sendFirstMessage(ChatDtos.SendFirstMessageRequest request) {

        ChatConversationEntity conversation = conversationRepository
                .findByUserPublicIdAndShopOwnerPublicId(request.userPublicId(), request.shopOwnerPublicId())
                .orElseGet(() -> {
                    ChatConversationEntity newConv = new ChatConversationEntity(
                            request.userPublicId(), request.shopOwnerPublicId());
                    return conversationRepository.save(newConv);
                });

        ChatMessageEntity message = new ChatMessageEntity(
                conversation.getId(),
                request.senderPublicId(),
                request.content(),
                ChatMessageEntity.MessageType.TEXT,
                null, null, null
        );

        messageRepository.save(message);
        conversation.updateLastMessageAt();
        conversationRepository.save(conversation);

        ChatDtos.MessageResponse response = toMessageResponse(message);
        messagingTemplate.convertAndSend("/topic/conversation/" + conversation.getId(), response);
        log.info("First message sent in new conversation: {}", conversation.getId());
        return ApiResponse.ok("First message sent", new ChatDtos.FirstMessageResponse(
                conversation.getId(),response
        ));
    }
}