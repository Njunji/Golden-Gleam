package com.zingo.integrations.zingochat.rest;

import com.zingo.integrations.zingochat.domain.dtos.ChatDtos;
import com.zingo.integrations.zingochat.domain.service.ChatService;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    /*// Start or get existing conversation between user and shop owner
    @PostMapping("/conversation")
    public ResponseEntity<ApiResponse<ChatDtos.ConversationResponse>> getOrCreateConversation(
            @RequestParam UUID userPublicId,
            @RequestParam UUID shopOwnerPublicId) {

        return ResponseEntity.ok(
                chatService.getOrCreateConversation(userPublicId, shopOwnerPublicId));
    }*/

    @PostMapping("/conversation")
    public ResponseEntity<ApiResponse<ChatDtos.ConversationResponse>> getOrCreateConversation(
            @RequestBody @Valid ChatDtos.CreateConversationRequest request) {
        return ResponseEntity.ok(chatService.getOrCreateConversation(request.userPublicId(), request.shopOwnerPublicId()));
    }

    // Get all conversations for a user
    @GetMapping("/conversations/user/{userPublicId}")
    public ResponseEntity<ApiResponse<List<ChatDtos.ConversationResponse>>> getUserConversations(
            @PathVariable UUID userPublicId) {

        return ResponseEntity.ok(chatService.getUserConversations(userPublicId));
    }

    // Get all conversations for a shop owner
    @GetMapping("/conversations/shop/{shopOwnerPublicId}")
    public ResponseEntity<ApiResponse<List<ChatDtos.ConversationResponse>>> getShopOwnerConversations(
            @PathVariable UUID shopOwnerPublicId) {

        return ResponseEntity.ok(chatService.getShopOwnerConversations(shopOwnerPublicId));
    }

    // Get paginated message history
    @GetMapping("/messages/{conversationId}")
    public ResponseEntity<ApiResponse<Page<ChatDtos.MessageResponse>>> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(chatService.getMessages(conversationId, page, size));
    }

    // Upload image or file
    @PostMapping("/messages/{conversationId}/upload")
    public ResponseEntity<ApiResponse<ChatDtos.FileUploadResponse>> uploadFile(
            @PathVariable UUID conversationId,
            @RequestParam UUID senderPublicId,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(chatService.uploadFile(conversationId, senderPublicId, file));
    }

    // Mark messages as read
    @PatchMapping("/messages/{conversationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @PathVariable UUID conversationId,
            @RequestParam UUID readerPublicId) {

        return ResponseEntity.ok(chatService.markAsRead(conversationId, readerPublicId));
    }

    // Get unread count
    @GetMapping("/messages/{conversationId}/unread")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            @PathVariable UUID conversationId,
            @RequestParam UUID readerPublicId) {

        return ResponseEntity.ok(chatService.getUnreadCount(conversationId, readerPublicId));
    }

    // Send first message (creates conversation if needed)
    @PostMapping("/messages/first")
    public ResponseEntity<ApiResponse<ChatDtos.FirstMessageResponse>> sendFirstMessage(
            @RequestBody ChatDtos.SendFirstMessageRequest request) {

        return ResponseEntity.ok(chatService.sendFirstMessage(request));
    }
}
