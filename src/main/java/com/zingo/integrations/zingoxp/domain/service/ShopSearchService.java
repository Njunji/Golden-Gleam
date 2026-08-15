package com.zingo.integrations.zingoxp.domain.service;

import com.zingo.integrations.zingochat.domain.repository.ChatConversationRepository;
import com.zingo.integrations.zingochat.domain.entity.ChatConversationEntity;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoxp.config.GoogleMapsConfig;
import com.zingo.integrations.zingoxp.domain.dtos.ZingoXPDtos;
import com.zingo.integrations.zingoxp.domain.entity.ShopProduct;
import com.zingo.integrations.zingoxp.domain.entity.ShopProfile;
import com.zingo.integrations.zingoxp.domain.repository.ShopProductRepository;
import com.zingo.integrations.zingoxp.domain.repository.ShopProfileRepository;
import com.zingo.integrations.zingoxp.domain.repository.XPConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ShopSearchService {

    private final ShopProfileRepository shopProfileRepository;
    private final ShopProductRepository shopProductRepository;
    private final XPConfigRepository    xpConfigRepository;
    private final ChatConversationRepository conversationRepository;
    private final GoogleMapsConfig      googleMapsConfig;

    public ShopSearchService(ShopProfileRepository shopProfileRepository,
                             ShopProductRepository shopProductRepository,
                             XPConfigRepository xpConfigRepository,
                             ChatConversationRepository conversationRepository,
                             GoogleMapsConfig googleMapsConfig) {
        this.shopProfileRepository  = shopProfileRepository;
        this.shopProductRepository  = shopProductRepository;
        this.xpConfigRepository     = xpConfigRepository;
        this.conversationRepository = conversationRepository;
        this.googleMapsConfig       = googleMapsConfig;
    }

    public ApiResponse<ZingoXPDtos.SearchResponse> search(
            UUID userPublicId, ZingoXPDtos.SearchRequest request) {

        // 1 — get configured radius from DB
        double radiusKm = xpConfigRepository.findByKey("SEARCH_RADIUS_KM")
                .map(c -> Double.parseDouble(c.getValue()))
                .orElse(5.0);

        // 2 — find all active shops within radius
        List<ShopProfile> nearbyShops = shopProfileRepository.findShopsWithinRadius(
                request.userLatitude(), request.userLongitude(), radiusKm);

        if (nearbyShops.isEmpty()) {
            return ApiResponse.ok("No shops found nearby", new ZingoXPDtos.SearchResponse(
                    request.query(), request.userLatitude(), request.userLongitude(),
                    radiusKm, 0, List.of()
            ));
        }

        // 3 — find matching products in those shops
        List<UUID> shopIds = nearbyShops.stream()
                .map(ShopProfile::getPublicId)
                .toList();

        List<ShopProduct> matchingProducts = shopProductRepository
                .searchInShops(shopIds, request.query());

        // 4 — group products by shop, build results
        List<ZingoXPDtos.NearbyShopResult> results = nearbyShops.stream()
                .map(shop -> {
                    List<ZingoXPDtos.ShopProductResponse> shopProducts = matchingProducts
                            .stream()
                            .filter(p -> p.getShopId().equals(shop.getPublicId()))
                            .map(this::toProductResponse)
                            .toList();

                    // Only include shops that have matching products
                    if (shopProducts.isEmpty()) return null;

                    double distance = calculateDistance(
                            request.userLatitude(), request.userLongitude(),
                            shop.getLatitude(), shop.getLongitude()
                    );

                    // Pre-create or fetch conversation for instant chat
                    UUID conversationId = getOrCreateConversation(
                            userPublicId, shop.getOwnerPublicId());

                    String directionsUrl = googleMapsConfig.buildDirectionsUrl(
                            request.userLatitude(), request.userLongitude(),
                            shop.getLatitude(), shop.getLongitude()
                    );

                    String staticMapUrl = googleMapsConfig.buildStaticMapUrl(
                            shop.getLatitude(), shop.getLongitude(), shop.getShopName()
                    );

                    return new ZingoXPDtos.NearbyShopResult(
                            conversationId,
                            toShopResponse(shop),
                            shopProducts,
                            Math.round(distance * 100.0) / 100.0,
                            directionsUrl,
                            staticMapUrl
                    );
                })
                .filter(r -> r != null)
                .toList();

        log.info("Search '{}' — found {} shops within {}km for user {}",
                request.query(), results.size(), radiusKm, userPublicId);

        return ApiResponse.ok("Search complete", new ZingoXPDtos.SearchResponse(
                request.query(), request.userLatitude(), request.userLongitude(),
                radiusKm, results.size(), results
        ));
    }

    // ── HELPERS ───────────────────────────────────

    private UUID getOrCreateConversation(UUID userPublicId, UUID shopOwnerPublicId) {
        return conversationRepository
                .findByUserPublicIdAndShopOwnerPublicId(userPublicId, shopOwnerPublicId)
                .map(ChatConversationEntity::getId)
                .orElseGet(() -> {
                    ChatConversationEntity conv = new ChatConversationEntity(
                            userPublicId, shopOwnerPublicId);
                    return conversationRepository.save(conv).getId();
                });
    }

    // Haversine formula in Java (mirrors the SQL one for distance display)
    private double calculateDistance(double lat1, double lng1,
                                     double lat2, double lng2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng/2) * Math.sin(dLng/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    private ZingoXPDtos.ShopProfileResponse toShopResponse(ShopProfile s) {
        return new ZingoXPDtos.ShopProfileResponse(
                s.getPublicId(), s.getOwnerPublicId(), s.getShopName(),
                s.getDescription(), s.getPhoneNumber(), s.getEmail(),
                s.getImageUrl(), s.getLatitude(), s.getLongitude(),
                s.getAddress(), s.getCity(), s.getCountry(), s.isActive()
        );
    }

    private ZingoXPDtos.ShopProductResponse toProductResponse(ShopProduct p) {
        return new ZingoXPDtos.ShopProductResponse(
                p.getPublicId(), p.getShopId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getCategory(), p.getBrand(), p.getImageUrl(),
                p.isInStock(), p.getStockQuantity()
        );
    }
}