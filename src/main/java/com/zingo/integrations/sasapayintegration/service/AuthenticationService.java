package com.zingo.integrations.sasapayintegration.service;

import com.zingo.integrations.sasapayintegration.model.Authentication;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@EnableScheduling
public class AuthenticationService {
    @Value("${client.id}")
    private String clientId;

    @Value("${client.secret}")
    private String clientSecret;

    @Value("${auth.endpoint}")
    private String authEndpoint;


    @Getter
    private String accessToken;

    @Scheduled(fixedRate = 45 * 60 * 1000)
    public void generateAndSetAccessToken() {
        ResponseEntity<Authentication> response = generateAccessToken();
        if (response.getBody() != null) {
            if (response.getStatusCode().is2xxSuccessful()) {
                accessToken = response.getBody().getAccess_token();
                log.info("Access token refreshed successfully.");
            } else {
                log.error("Failed to refresh access token. HTTP Status: " + response.getBody());
            }
        } else {
            log.error("Failed to refresh access token. Response body is null.");
        }
    }

    public ResponseEntity<Authentication> generateAccessToken() {
        String credentials = clientId + ":" + clientSecret;
        String base64Credentials =  java.util.Base64.getEncoder().encodeToString(credentials.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + base64Credentials);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        log.info("Sending request to endpoint: " + authEndpoint);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<Authentication> response = restTemplate.exchange(
                    authEndpoint,
                    HttpMethod.GET,
                    entity,
                    Authentication.class);
            log.info("Response token sasaPay: " + response.getBody());

            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
        } catch (HttpClientErrorException.Unauthorized e) {
            log.error("Unauthorized error: " + e.getMessage());
            log.error("Response Unauthorized error from sasapay: " + e.getResponseBodyAsString());

            Authentication errorResponse = new Authentication();
            errorResponse.setStatus(false);
            errorResponse.setDetail(e.getResponseBodyAsString());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);

        } catch (HttpClientErrorException e) {
            log.error("HTTP error: " + e.getMessage());
            log.error("Response HTTP error from sasapay: " + e.getResponseBodyAsString());

            Authentication httpResponse = new Authentication();
            httpResponse.setStatus(false);
            httpResponse.setDetail(e.getResponseBodyAsString());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(httpResponse);
        } catch (Exception e) {
            log.error("Exception occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
