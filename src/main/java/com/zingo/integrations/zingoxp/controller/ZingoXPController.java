package com.zingo.integrations.zingoxp.controller;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoxp.domain.dtos.ZingoXPDtos;
import com.zingo.integrations.zingoxp.domain.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/xp")
public class ZingoXPController {

    private final ShopProfileService shopProfileService;
    private final ShopProductService shopProductService;
    private final ShopSearchService  shopSearchService;
    private final XPConfigService    xpConfigService;

    public ZingoXPController(ShopProfileService shopProfileService,
                             ShopProductService shopProductService,
                             ShopSearchService shopSearchService,
                             XPConfigService xpConfigService) {
        this.shopProfileService = shopProfileService;
        this.shopProductService = shopProductService;
        this.shopSearchService  = shopSearchService;
        this.xpConfigService    = xpConfigService;
    }

    // ── SHOP PROFILE ──────────────────────────────

    @PostMapping("/shop/profile")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProfileResponse>> createShopProfile(
            @RequestParam UUID ownerPublicId,
            @RequestBody ZingoXPDtos.CreateShopProfileRequest request) {
        return ResponseEntity.ok(shopProfileService.createShopProfile(ownerPublicId, request));
    }

    @GetMapping("/shop/profile/{ownerPublicId}")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProfileResponse>> getShopProfile(
            @PathVariable UUID ownerPublicId) {
        return ResponseEntity.ok(shopProfileService.getShopProfile(ownerPublicId));
    }

    @PutMapping("/shop/profile/{ownerPublicId}")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProfileResponse>> updateShopProfile(
            @PathVariable UUID ownerPublicId,
            @RequestBody ZingoXPDtos.UpdateShopProfileRequest request) {
        return ResponseEntity.ok(shopProfileService.updateShopProfile(ownerPublicId, request));
    }

    @PatchMapping("/shop/profile/{ownerPublicId}/location")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProfileResponse>> updateLocation(
            @PathVariable UUID ownerPublicId,
            @RequestBody ZingoXPDtos.UpdateShopLocationRequest request) {
        return ResponseEntity.ok(shopProfileService.updateLocation(ownerPublicId, request));
    }

    @PostMapping("/shop/profile/{ownerPublicId}/image")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProfileResponse>> uploadShopImage(
            @PathVariable UUID ownerPublicId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(shopProfileService.uploadShopImage(ownerPublicId, file));
    }

    // ── SHOP PRODUCTS ─────────────────────────────

    @PostMapping("/shop/{ownerPublicId}/products")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProductResponse>> addProduct(
            @PathVariable UUID ownerPublicId,
            @RequestBody ZingoXPDtos.CreateShopProductRequest request) {
        return ResponseEntity.ok(shopProductService.addProduct(ownerPublicId, request));
    }

    @GetMapping("/shop/{ownerPublicId}/products")
    public ResponseEntity<ApiResponse<List<ZingoXPDtos.ShopProductResponse>>> getProducts(
            @PathVariable UUID ownerPublicId) {
        return ResponseEntity.ok(shopProductService.getShopProducts(ownerPublicId));
    }

    @PutMapping("/shop/{ownerPublicId}/products/{productPublicId}")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProductResponse>> updateProduct(
            @PathVariable UUID ownerPublicId,
            @PathVariable UUID productPublicId,
            @RequestBody ZingoXPDtos.UpdateShopProductRequest request) {
        return ResponseEntity.ok(
                shopProductService.updateProduct(productPublicId, ownerPublicId, request));
    }

    @PostMapping("/shop/{ownerPublicId}/products/{productPublicId}/image")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ShopProductResponse>> uploadProductImage(
            @PathVariable UUID ownerPublicId,
            @PathVariable UUID productPublicId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(
                shopProductService.uploadProductImage(productPublicId, ownerPublicId, file));
    }

    // ── SEARCH ────────────────────────────────────

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<ZingoXPDtos.SearchResponse>> search(
            @RequestParam UUID userPublicId,
            @RequestBody ZingoXPDtos.SearchRequest request) {
        return ResponseEntity.ok(shopSearchService.search(userPublicId, request));
    }

    // ── ADMIN CONFIG ──────────────────────────────

    @GetMapping("/admin/config/{key}")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ConfigResponse>> getConfig(
            @PathVariable String key) {
        return ResponseEntity.ok(xpConfigService.getConfig(key));
    }

    @PutMapping("/admin/config/{key}")
    public ResponseEntity<ApiResponse<ZingoXPDtos.ConfigResponse>> updateConfig(
            @PathVariable String key,
            @RequestBody ZingoXPDtos.UpdateConfigRequest request) {
        return ResponseEntity.ok(xpConfigService.updateConfig(key, request.value()));
    }
}