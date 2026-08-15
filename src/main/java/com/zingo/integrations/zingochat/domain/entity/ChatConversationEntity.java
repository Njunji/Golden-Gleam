package com.zingo.integrations.zingochat.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_conversation",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_public_id", "shop_owner_public_id"}
        ))
public class ChatConversationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_public_id", nullable = false)
    private UUID userPublicId;

    @Column(name = "shop_owner_public_id", nullable = false)
    private UUID shopOwnerPublicId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "last_message_at")
    private Instant lastMessageAt;

    protected ChatConversationEntity() {}

    public ChatConversationEntity(UUID userPublicId, UUID shopOwnerPublicId) {
        this.id = UUID.randomUUID();
        this.userPublicId = userPublicId;
        this.shopOwnerPublicId = shopOwnerPublicId;
        this.createdAt = Instant.now();
    }

    public void updateLastMessageAt() {
        this.lastMessageAt = Instant.now();
    }

    // Getters
    public UUID getId()                  { return id; }
    public UUID getUserPublicId()        { return userPublicId; }
    public UUID getShopOwnerPublicId()   { return shopOwnerPublicId; }
    public Instant getCreatedAt()        { return createdAt; }
    public Instant getLastMessageAt()    { return lastMessageAt; }
}