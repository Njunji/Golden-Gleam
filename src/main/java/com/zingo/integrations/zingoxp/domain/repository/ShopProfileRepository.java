package com.zingo.integrations.zingoxp.domain.repository;

import com.zingo.integrations.zingoxp.domain.entity.ShopProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShopProfileRepository extends JpaRepository<ShopProfile, Long> {

    Optional<ShopProfile> findByPublicId(UUID publicId);
    Optional<ShopProfile> findByOwnerPublicId(UUID ownerPublicId);
    boolean existsByOwnerPublicId(UUID ownerPublicId);

    // Haversine formula — finds all active shops within radius km
    @Query(value = """
        SELECT * FROM shop_profile s
        WHERE s.is_active = true
        AND (
            6371 * acos(
                cos(radians(:lat)) * cos(radians(s.latitude))
                * cos(radians(s.longitude) - radians(:lng))
                + sin(radians(:lat)) * sin(radians(s.latitude))
            )
        ) <= :radiusKm
        ORDER BY (
            6371 * acos(
                cos(radians(:lat)) * cos(radians(s.latitude))
                * cos(radians(s.longitude) - radians(:lng))
                + sin(radians(:lat)) * sin(radians(s.latitude))
            )
        ) ASC
        """, nativeQuery = true)
    List<ShopProfile> findShopsWithinRadius(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );
}