package com.zingo.integrations.zingoecommerce.order.controller;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.ApiResponse;
import com.zingo.integrations.zingoecommerce.order.domain.dtos.AuthDtos;
import com.zingo.integrations.zingoecommerce.order.domain.user.service.TokenProvider;
import com.zingo.integrations.zingoecommerce.order.domain.user.service.UserLoginService;
import com.zingo.integrations.zingoecommerce.order.domain.user.service.UserRegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRegistrationService registrationService;
    private final UserLoginService loginService;
    private final TokenProvider tokenProvider;

    public AuthController(UserRegistrationService registrationService,
                          UserLoginService loginService,
                          TokenProvider tokenProvider) {
        this.registrationService = registrationService;
        this.loginService = loginService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/register/initiate")
    public ResponseEntity<ApiResponse<AuthDtos.RegisterInitiateResponse>> initiateRegistration(
            @RequestBody AuthDtos.RegisterInitiateRequest request) {

        ApiResponse<AuthDtos.RegisterInitiateResponse> response = registrationService
                .initiateRegistration(request.phoneNumber(), request.firstname(),
                        request.lastname(), request.email());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/shop/initiate")
    public ResponseEntity<ApiResponse<AuthDtos.RegisterInitiateResponse>> initiateShopOwnerRegistration(
            @RequestBody AuthDtos.ShopOwnerRegisterInitiateRequest request) {

        ApiResponse<AuthDtos.RegisterInitiateResponse> response = registrationService.initiateShopOwnerRegistration(
                        request.phoneNumber(), request.firstname(),
                        request.lastname(), request.email(), request.shopName()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(
            @RequestHeader(value = "X-Registration-Token", required = false) String registrationToken,
            @RequestBody AuthDtos.VerifyOtpRequest request) {

        if (registrationToken == null || registrationToken.isBlank()) {
            return ResponseEntity.ok(ApiResponse.error("Registration token is required"));
        }

        ApiResponse<Void> response = registrationService.verifyOtp(registrationToken, request.otp());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/set-pin")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> setPin(
            @RequestHeader(value = "X-Registration-Token", required = false) String registrationToken,
            @RequestParam(defaultValue = "false") boolean rememberMe,
            @RequestBody AuthDtos.SetPinRequest request) {

        if (registrationToken == null || registrationToken.isBlank()) {
            return ResponseEntity.ok(ApiResponse.error("Registration token is required"));
        }

        ApiResponse<AuthDtos.AuthResponse> response = registrationService
                .setPin(registrationToken, request.pin(), request.confirmPin(), rememberMe);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> login(
            @RequestBody AuthDtos.LoginRequest request,
            @RequestParam(defaultValue = "false") boolean rememberMe) {

        ApiResponse<AuthDtos.AuthResponse> response = loginService
                .login(request.phoneNumber(), request.pin(), rememberMe);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> refresh(
            @RequestHeader("Authorization") String authorization) {

        String refreshToken = authorization.replace("Bearer ", "");

        if (!tokenProvider.isRefreshToken(refreshToken)) {
            return ResponseEntity.ok(ApiResponse.error("Invalid or expired refresh token"));
        }

        String userPublicId = tokenProvider.getUserPublicIdFromToken(refreshToken);

        return ResponseEntity.ok(ApiResponse.ok("Token refreshed",
                new AuthDtos.AuthResponse("new-access-token", refreshToken, userPublicId, null)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully"));
    }
}