package com.zingo.integrations.zingoxp.domain.dtos;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class ZingoXPDtos {

    // ── SHOP PROFILE ──────────────────────────────

    public record CreateShopProfileRequest(
            String shopName,
            String description,
            String phoneNumber,
            String email,
            double latitude,
            double longitude,
            String address,
            String city,
            String country
    ) {}

    public record UpdateShopProfileRequest(
            String shopName,
            String description,
            String phoneNumber,
            String email,
            String address,
            String city,
            String country
    ) {}

    public record UpdateShopLocationRequest(
            double latitude,
            double longitude,
            String address
    ) {}

    public record ShopProfileResponse(
            UUID publicId,
            UUID ownerPublicId,
            String shopName,
            String description,
            String phoneNumber,
            String email,
            String imageUrl,
            double latitude,
            double longitude,
            String address,
            String city,
            String country,
            boolean isActive
    ) {}

    // ── SHOP PRODUCT ──────────────────────────────

    public record CreateShopProductRequest(
            String name,
            String description,
            BigDecimal price,
            String category,
            String brand,
            int stockQuantity
    ) {}

    public record UpdateShopProductRequest(
            String name,
            String description,
            BigDecimal price,
            String category,
            String brand,
            int stockQuantity,
            boolean inStock,
            boolean isActive
    ) {}

    public record ShopProductResponse(
            UUID publicId,
            UUID shopId,
            String name,
            String description,
            BigDecimal price,
            String category,
            String brand,
            String imageUrl,
            boolean inStock,
            int stockQuantity
    ) {}

    // ── SEARCH ────────────────────────────────────

    public record SearchRequest(
            String query,
            double userLatitude,
            double userLongitude
    ) {}

    public record NearbyShopResult(
            UUID conversationId,        // pre-created for instant chat
            ShopProfileResponse shop,
            List<ShopProductResponse> matchingProducts,
            double distanceKm,
            String directionsUrl,       // Google Maps directions URL
            String staticMapUrl         // Google Static Maps preview image
    ) {}

    public record SearchResponse(
            String query,
            double userLatitude,
            double userLongitude,
            double radiusKm,
            int totalResults,
            List<NearbyShopResult> results
    ) {}

    // ── ADMIN CONFIG ──────────────────────────────

    public record UpdateConfigRequest(
            String value
    ) {}

    public record ConfigResponse(
            String key,
            String value,
            String description
    ) {}
}
