package com.zingo.integrations.zingoxp.domain.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoxp.domain.dtos.ZingoXPDtos;
import com.zingo.integrations.zingoxp.domain.entity.ShopProduct;
import com.zingo.integrations.zingoxp.domain.entity.ShopProfile;
import com.zingo.integrations.zingoxp.domain.repository.ShopProductRepository;
import com.zingo.integrations.zingoxp.domain.repository.ShopProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class ShopProductService {

    private final ShopProductRepository shopProductRepository;
    private final ShopProfileRepository shopProfileRepository;
    private static final String UPLOAD_DIR = "uploads/products/";

    public ShopProductService(ShopProductRepository shopProductRepository,
                              ShopProfileRepository shopProfileRepository) {
        this.shopProductRepository = shopProductRepository;
        this.shopProfileRepository = shopProfileRepository;
    }

    public ApiResponse<ZingoXPDtos.ShopProductResponse> addProduct(
            UUID ownerPublicId, ZingoXPDtos.CreateShopProductRequest request) {

        ShopProfile shop = shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .orElse(null);

        if (shop == null) return ApiResponse.error("Shop profile not found. Create one first.");

        ShopProduct product = new ShopProduct(
                shop.getPublicId(), request.name(), request.description(),
                request.price(), request.category(), request.brand(),
                request.stockQuantity()
        );

        shopProductRepository.save(product);
        return ApiResponse.ok("Product added", toResponse(product));
    }

    public ApiResponse<List<ZingoXPDtos.ShopProductResponse>> getShopProducts(UUID ownerPublicId) {
        ShopProfile shop = shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .orElse(null);

        if (shop == null) return ApiResponse.error("Shop profile not found");

        List<ZingoXPDtos.ShopProductResponse> products = shopProductRepository
                .findByShopIdAndIsActiveTrue(shop.getPublicId())
                .stream().map(this::toResponse).toList();

        return ApiResponse.ok("Products fetched", products);
    }

    public ApiResponse<ZingoXPDtos.ShopProductResponse> updateProduct(
            UUID productPublicId, UUID ownerPublicId,
            ZingoXPDtos.UpdateShopProductRequest request) {

        ShopProfile shop = shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .orElse(null);

        if (shop == null) return ApiResponse.error("Shop profile not found");

        return shopProductRepository.findByPublicId(productPublicId)
                .map(product -> {
                    if (!product.getShopId().equals(shop.getPublicId())) {
                        return ApiResponse.<ZingoXPDtos.ShopProductResponse>error(
                                "Product does not belong to your shop");
                    }
                    product.update(
                            request.name(), request.description(), request.price(),
                            request.category(), request.brand(), request.stockQuantity(),
                            request.inStock(), request.isActive()
                    );
                    shopProductRepository.save(product);
                    return ApiResponse.ok("Product updated", toResponse(product));
                })
                .orElse(ApiResponse.error("Product not found"));
    }

    public ApiResponse<ZingoXPDtos.ShopProductResponse> uploadProductImage(
            UUID productPublicId, UUID ownerPublicId, MultipartFile file) {

        if (file.isEmpty()) return ApiResponse.error("File is empty");
        if (file.getSize() > 5 * 1024 * 1024) return ApiResponse.error("Image must be under 5MB");

        ShopProfile shop = shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .orElse(null);

        if (shop == null) return ApiResponse.error("Shop profile not found");

        return shopProductRepository.findByPublicId(productPublicId)
                .map(product -> {
                    if (!product.getShopId().equals(shop.getPublicId())) {
                        return ApiResponse.<ZingoXPDtos.ShopProductResponse>error(
                                "Product does not belong to your shop");
                    }
                    try {
                        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                        Path uploadPath = Paths.get(UPLOAD_DIR);
                        Files.createDirectories(uploadPath);
                        Files.write(uploadPath.resolve(fileName), file.getBytes());
                        product.updateImage("/xp/products/images/" + fileName);
                        shopProductRepository.save(product);
                        return ApiResponse.ok("Product image uploaded", toResponse(product));
                    } catch (IOException e) {
                        log.error("Failed to upload product image: {}", e.getMessage(), e);
                        return ApiResponse.<ZingoXPDtos.ShopProductResponse>error(
                                "Failed to upload image");
                    }
                })
                .orElse(ApiResponse.error("Product not found"));
    }

    private ZingoXPDtos.ShopProductResponse toResponse(ShopProduct p) {
        return new ZingoXPDtos.ShopProductResponse(
                p.getPublicId(), p.getShopId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getCategory(), p.getBrand(), p.getImageUrl(),
                p.isInStock(), p.getStockQuantity()
        );
    }
}
