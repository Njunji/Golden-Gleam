package com.zingo.integrations.zingochat.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_message")
public class ChatMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(name = "sender_public_id", nullable = false)
    private UUID senderPublicId;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private MessageType messageType;

    @Column(name = "file_url")
    private String fileUrl;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt = Instant.now();

    @Column(name = "read_at")
    private Instant readAt;

    public enum MessageType {
        TEXT, IMAGE, FILE
    }

    protected ChatMessageEntity() {}

    public ChatMessageEntity(UUID conversationId, UUID senderPublicId,
                             String content, MessageType messageType,
                             String fileUrl, String fileName, Long fileSize) {
        this.conversationId = conversationId;
        this.senderPublicId = senderPublicId;
        this.content = content;
        this.messageType = messageType;
        this.fileUrl = fileUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.sentAt = Instant.now();
    }

    public void markAsRead() { this.readAt = Instant.now(); }

    // Getters
    public UUID getId()              { return id; }
    public UUID getConversationId()  { return conversationId; }
    public UUID getSenderPublicId()  { return senderPublicId; }
    public String getContent()       { return content; }
    public MessageType getMessageType() { return messageType; }
    public String getFileUrl()       { return fileUrl; }
    public String getFileName()      { return fileName; }
    public Long getFileSize()        { return fileSize; }
    public Instant getSentAt()       { return sentAt; }
    public Instant getReadAt()       { return readAt; }
}