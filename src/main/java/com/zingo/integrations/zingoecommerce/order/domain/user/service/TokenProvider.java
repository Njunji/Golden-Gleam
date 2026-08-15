package com.zingo.integrations.zingoecommerce.order.domain.user.service;

import com.zingo.integrations.zingoecommerce.order.domain.dtos.AuthDtos;
import com.zingo.integrations.zingoecommerce.order.domain.user.aggregate.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class TokenProvider {

    private final SecretKey key;
    private final long accessTokenValidity;   // e.g., 30 minutes
    private final long refreshTokenValidity;  // e.g., 7 or 30 days

    public TokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-validity:1800000}") long accessTokenValidity,     // 30 min default
            @Value("${jwt.refresh-token-validity:604800000}") long refreshTokenValidity) { // 7 days default
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    public AuthDtos.AuthResponse generateTokens(User user, boolean rememberMe) {
        String accessToken = generateAccessToken(user);
        long refreshDuration = rememberMe ? refreshTokenValidity * 4 : refreshTokenValidity; // 28 days if rememberMe

        String refreshToken = generateRefreshToken(user, refreshDuration);

        return new AuthDtos.AuthResponse(
                accessToken,
                refreshToken,
                user.getUserPublicId().value().toString(),
                user.getPhoneNumber().value()
        );
    }

    private String generateAccessToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValidity);

        return Jwts.builder()
                .subject(user.getUserPublicId().value().toString())
                .claim("phone", user.getPhoneNumber().value())
                .claim("authorities", user.getAuthorities().stream()
                        .map(a -> a.getName().name())
                        .toList())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    private String generateRefreshToken(User user, long duration) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + duration);

        return Jwts.builder()
                .subject(user.getUserPublicId().value().toString())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public String getUserPublicIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    public boolean isRefreshToken(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return "refresh".equals(claims.get("type"));
    }
}