package com.zingo.integrations.mpesaintegration.service;

import com.zingo.integrations.mpesaintegration.dto.AccessToken;
import com.zingo.integrations.mpesaintegration.http.MpesaAuthClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class MpesaAuthenticationService {
    private final MpesaAuthClient mpesaAuthClient;
    private String accessToken;
    private LocalDateTime expiryTime;
    //private LocalDateTime tokenExpiryTime;


    //this map will be used to store the access token in memory
    HashMap<String, String> tokenData = new HashMap<>();
/*
    public String accessToken() {
        if (tokenData != null && tokenData.containsKey("access_token") && tokenData.containsKey("expires_in")) {
            //the token expires in 1 hour
            // we regenerate it if it has a minute or less before it expires.
            if (LocalDateTime.parse(tokenData.get("expires_in")).isAfter(LocalDateTime.now().plusSeconds(60L))) {
                return tokenData.get("access_token");
            }
        }

        return generateToken();
    }

    private String generateToken() {
        AccessToken accessToken = mpesaAuthClient.generateToken();
        tokenData.put("access_token", accessToken.access_token());
        tokenData.put("expires_in", LocalDateTime.now().plusSeconds(accessToken.expires_in()).toString());
        return accessToken.access_token();
    }*/

    public String accessToken() {
        if (accessToken != null && expiryTime != null &&
                expiryTime.isAfter(LocalDateTime.now().plusSeconds(60))) {
            return accessToken;
        }
        return generateNewToken();
    }

    private String generateNewToken() {
        try {
            AccessToken tokenResponse = mpesaAuthClient.generateToken();

            this.accessToken = tokenResponse.access_token();
            this.expiryTime = LocalDateTime.now().plusSeconds(tokenResponse.expires_in());

            log.info("✅ M-Pesa Access Token generated successfully. Expires in {} seconds", tokenResponse.expires_in());
            return this.accessToken;
        } catch (Exception e) {
            log.error("❌ Failed to generate M-Pesa access token", e);
            throw new RuntimeException("Failed to obtain M-Pesa access token. Check Consumer Key/Secret and network.", e);
        }
    }
    /**
     * this method
     * @return
     */
    public String bearerString(){
        return "Bearer "+accessToken();
    }
}
