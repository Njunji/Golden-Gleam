package com.zingo.integrations.zingoxp.domain.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoxp.domain.dtos.ZingoXPDtos;
import com.zingo.integrations.zingoxp.domain.entity.ShopProfile;
import com.zingo.integrations.zingoxp.domain.repository.ShopProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class ShopProfileService {

    private final ShopProfileRepository shopProfileRepository;
    private static final String UPLOAD_DIR = "uploads/shops/";

    public ShopProfileService(ShopProfileRepository shopProfileRepository) {
        this.shopProfileRepository = shopProfileRepository;
    }

    public ApiResponse<ZingoXPDtos.ShopProfileResponse> createShopProfile(
            UUID ownerPublicId, ZingoXPDtos.CreateShopProfileRequest request) {

        if (shopProfileRepository.existsByOwnerPublicId(ownerPublicId)) {
            return ApiResponse.error("Shop profile already exists for this owner");
        }

        ShopProfile shop = new ShopProfile(
                ownerPublicId, request.shopName(), request.description(),
                request.phoneNumber(), request.email(), request.latitude(),
                request.longitude(), request.address(), request.city(), request.country()
        );

        shopProfileRepository.save(shop);
        log.info("Shop profile created for owner: {}", ownerPublicId);

        return ApiResponse.ok("Shop profile created", toResponse(shop));
    }

    public ApiResponse<ZingoXPDtos.ShopProfileResponse> getShopProfile(UUID ownerPublicId) {
        return shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .map(s -> ApiResponse.ok("Shop profile fetched", toResponse(s)))
                .orElse(ApiResponse.error("Shop profile not found"));
    }

    public ApiResponse<ZingoXPDtos.ShopProfileResponse> updateShopProfile(
            UUID ownerPublicId, ZingoXPDtos.UpdateShopProfileRequest request) {

        return shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .map(shop -> {
                    shop.updateDetails(
                            request.shopName(), request.description(),
                            request.phoneNumber(), request.email(),
                            request.address(), request.city(), request.country()
                    );
                    shopProfileRepository.save(shop);
                    return ApiResponse.ok("Shop profile updated", toResponse(shop));
                })
                .orElse(ApiResponse.error("Shop profile not found"));
    }

    public ApiResponse<ZingoXPDtos.ShopProfileResponse> updateLocation(
            UUID ownerPublicId, ZingoXPDtos.UpdateShopLocationRequest request) {

        return shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .map(shop -> {
                    shop.updateLocation(
                            request.latitude(), request.longitude(), request.address());
                    shopProfileRepository.save(shop);
                    log.info("Shop location updated for owner: {}", ownerPublicId);
                    return ApiResponse.ok("Shop location updated", toResponse(shop));
                })
                .orElse(ApiResponse.error("Shop profile not found"));
    }

    public ApiResponse<ZingoXPDtos.ShopProfileResponse> uploadShopImage(
            UUID ownerPublicId, MultipartFile file) {

        if (file.isEmpty()) return ApiResponse.error("File is empty");
        if (file.getSize() > 5 * 1024 * 1024) return ApiResponse.error("Image must be under 5MB");

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ApiResponse.error("Only image files are allowed");
        }

        return shopProfileRepository.findByOwnerPublicId(ownerPublicId)
                .map(shop -> {
                    try {
                        String fileName  = UUID.randomUUID() + "_" + file.getOriginalFilename();
                        Path uploadPath  = Paths.get(UPLOAD_DIR);
                        Files.createDirectories(uploadPath);
                        Files.write(uploadPath.resolve(fileName), file.getBytes());

                        String imageUrl = "/xp/shops/images/" + fileName;
                        shop.updateImage(imageUrl);
                        shopProfileRepository.save(shop);

                        return ApiResponse.ok("Shop image uploaded", toResponse(shop));
                    } catch (IOException e) {
                        log.error("Failed to upload shop image: {}", e.getMessage(), e);
                        return ApiResponse.<ZingoXPDtos.ShopProfileResponse>error(
                                "Failed to upload image");
                    }
                })
                .orElse(ApiResponse.error("Shop profile not found"));
    }

    private ZingoXPDtos.ShopProfileResponse toResponse(ShopProfile s) {
        return new ZingoXPDtos.ShopProfileResponse(
                s.getPublicId(), s.getOwnerPublicId(), s.getShopName(),
                s.getDescription(), s.getPhoneNumber(), s.getEmail(),
                s.getImageUrl(), s.getLatitude(), s.getLongitude(),
                s.getAddress(), s.getCity(), s.getCountry(), s.isActive()
        );
    }
}