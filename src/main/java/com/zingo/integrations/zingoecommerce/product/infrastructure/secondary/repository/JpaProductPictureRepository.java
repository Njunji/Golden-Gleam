package com.zingo.integrations.zingoecommerce.product.infrastructure.secondary.repository;

import com.zingo.integrations.zingoecommerce.product.infrastructure.secondary.entity.PictureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaProductPictureRepository extends JpaRepository<PictureEntity, Long> {
}