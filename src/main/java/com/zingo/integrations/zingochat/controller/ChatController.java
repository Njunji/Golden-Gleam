package com.zingo.integrations.zingochat.controller;

import com.zingo.integrations.zingochat.domain.dtos.ChatDtos;
import com.zingo.integrations.zingochat.domain.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Client sends to /app/chat.send
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatDtos.SendMessageRequest request) {
        chatService.sendTextMessage(request);
    }
}
