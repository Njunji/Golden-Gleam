package com.zingo.integrations.zingoxp.domain.repository;

import com.zingo.integrations.zingoxp.domain.entity.ShopProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShopProductRepository extends JpaRepository<ShopProduct, Long> {

    Optional<ShopProduct> findByPublicId(UUID publicId);
    List<ShopProduct> findByShopIdAndIsActiveTrue(UUID shopId);

    // Search products by name or category (case-insensitive)
    @Query("""
        SELECT p FROM ShopProduct p
        WHERE p.shopId IN :shopIds
        AND p.isActive = true
        AND p.inStock = true
        AND (
            LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%'))
        )
        """)
    List<ShopProduct> searchInShops(
            @Param("shopIds") List<UUID> shopIds,
            @Param("query") String query
    );
}