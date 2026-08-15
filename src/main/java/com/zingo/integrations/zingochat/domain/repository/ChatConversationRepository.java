package com.zingo.integrations.zingochat.domain.repository;

import com.zingo.integrations.zingochat.domain.entity.ChatConversationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatConversationRepository extends JpaRepository<ChatConversationEntity, UUID> {

    Optional<ChatConversationEntity> findByUserPublicIdAndShopOwnerPublicId(
            UUID userPublicId, UUID shopOwnerPublicId);

    // All conversations for a user
    List<ChatConversationEntity> findByUserPublicIdOrderByLastMessageAtDesc(UUID userPublicId);

    // All conversations for a shop owner
    List<ChatConversationEntity> findByShopOwnerPublicIdOrderByLastMessageAtDesc(UUID shopOwnerPublicId);
}
