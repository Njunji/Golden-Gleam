package com.zingo.integrations.sasapayintegration.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zingo.integrations.sasapayintegration.enums.TransactionStatus;
import com.zingo.integrations.sasapayintegration.repository.TransactionRepository;
import com.zingo.integrations.sasapayintegration.model.B2CRequest;
import com.zingo.integrations.sasapayintegration.model.B2CResponse;
import com.zingo.integrations.sasapayintegration.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class B2CService {

    private final AuthenticationService authenticationService;
    private final TransactionRepository transactionRepository;

    @Value("${utilities.B2CEndpoint}")
    private String utilitiesB2CEndpoint;

    public ResponseEntity<B2CResponse> makeB2CPayment(B2CRequest request) {
        String accessToken = authenticationService.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<B2CRequest> entity = new HttpEntity<>(request, headers);

        log.info("Sending request to endpoint: {}", utilitiesB2CEndpoint);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<B2CResponse> response = restTemplate.exchange(
                    utilitiesB2CEndpoint,
                    HttpMethod.POST,
                    entity,
                    B2CResponse.class);

            // Log the response details individually
            B2CResponse responseBody = response.getBody();
            assert responseBody != null;
            log.info("Response back from sasaPay - ResponseCode: {}, ResponseDescription:{},Detail:{},B2CRequestID:{},ConversationID:{}, OriginatorConversationID: {}",
                    responseBody.getResponseCode(),
                    responseBody.getResponseDescription(),
                    responseBody.getDetail(),
                    responseBody.getB2CRequestID(),
                    responseBody.getConversationID(),
                    responseBody.getOriginatorConversationID()
            );


            return ResponseEntity.status(response.getStatusCode()).body(responseBody);

        } catch (HttpClientErrorException.Unauthorized e) {
            authenticationService.generateAndSetAccessToken();
            // Retry the request after refreshing the access token
            return makeB2CPayment(request);
        } catch (HttpClientErrorException e) {
            log.error("HTTP error: {}", e.getMessage());
            log.error("Response HTTP error from sasapay: {}", e.getResponseBodyAsString());

            String reason = "";
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode responseJson = objectMapper.readTree(e.getResponseBodyAsString());
                JsonNode detailNode = responseJson.get("detail");
                if (detailNode != null) {
                    reason = detailNode.asText();
                } else {
                    // If "detail" field doesn't exist, use the error message itself
                    reason = responseJson.get("message").asText();
                }
            } catch (Exception ex) {
                log.error("Error parsing response body: {}", ex.getMessage());
            }

            log.error("Marking transaction as FAILED. Reason: {}", reason);

            Transaction transaction = new Transaction();
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setReason(reason);
            transactionRepository.save(transaction);

            // Create a response with status and detail
            B2CResponse httpResponse = new B2CResponse();
            httpResponse.setStatus(false);
            httpResponse.setDetail(e.getResponseBodyAsString());


            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
