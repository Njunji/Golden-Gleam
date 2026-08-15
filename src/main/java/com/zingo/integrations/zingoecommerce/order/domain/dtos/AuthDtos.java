package com.zingo.integrations.zingoecommerce.order.domain.dtos;

public class AuthDtos {

    public record RegisterInitiateRequest(
            String phoneNumber,
            String firstname,
            String lastname,
            String email
    ) {}

    public record RegisterInitiateResponse(
            String registrationToken,
            String maskedEmail
    ) {}

    public record VerifyOtpRequest(
            String otp
    ) {}


    public record SetPinRequest(
            String pin,
            String confirmPin
    ) {}

    public record LoginRequest(
            String phoneNumber,
            String pin
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String userPublicId,
            String phoneNumber
    ) {}

    public record ShopOwnerRegisterInitiateRequest(
            String phoneNumber,
            String firstname,
            String lastname,
            String email,
            String shopName
    ) {}
}
