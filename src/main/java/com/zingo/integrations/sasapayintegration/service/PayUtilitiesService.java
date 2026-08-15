package com.zingo.integrations.sasapayintegration.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zingo.integrations.sasapayintegration.enums.TransactionStatus;
import com.zingo.integrations.sasapayintegration.model.PayUtilities;
import com.zingo.integrations.sasapayintegration.model.PayUtilitiesResponse;
import com.zingo.integrations.sasapayintegration.model.Transaction;
import com.zingo.integrations.sasapayintegration.repository.TransactionRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayUtilitiesService {

    private final AuthenticationService authenticationService;
    private final TransactionRepository transactionRepository;
    private final HttpServletRequest request;

    @Value("${utilities.pay-utilities-endpoint}")
    private String utilitiesEndpoint;

    public ResponseEntity<PayUtilitiesResponse> makeUtilityPayment(PayUtilities request) {
        String accessToken = authenticationService.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<PayUtilities> entity = new HttpEntity<>(request, headers);

        log.info("Sending request to endpoint: {}", utilitiesEndpoint);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<PayUtilitiesResponse> response = restTemplate.exchange(
                    utilitiesEndpoint,
                    HttpMethod.POST,
                    entity,
                    PayUtilitiesResponse.class);

            PayUtilitiesResponse responseBody = response.getBody();
            assert responseBody != null;
            log.info("Response back from sasaPay - status: {}, merchantReference: {}, checkoutRequestId: {}",
                    responseBody.getStatus(),  responseBody.getMerchantReference(), responseBody.getCheckoutRequestId());

            return ResponseEntity.status(response.getStatusCode()).body(responseBody);

        } catch (HttpClientErrorException.Unauthorized e) {
            authenticationService.generateAndSetAccessToken();
            return makeUtilityPayment(request);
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

            PayUtilitiesResponse httpResponse = new PayUtilitiesResponse();
            httpResponse.setStatus(false);
            httpResponse.setDetail(e.getResponseBodyAsString());


            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    public ResponseEntity<List<Transaction>> fetchFailedTransactions() {
        log.info("Fetching failed transactions from the database.");
        List<Transaction> transactions = transactionRepository.findAll();

        for (Transaction transaction : transactions) {
            if (transaction.getReason() != null) {
                return ResponseEntity.status(HttpStatus.FOUND).body(transactions);
            }
        }

        return ResponseEntity.ok(transactions);
    }

    public ResponseEntity<List<Transaction>> fetchTransactions() {
        log.info("Fetching all transactions from the database.");

        List<Transaction> transactions = transactionRepository.findAll();
        if (transactions.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(transactions);
        }
        return ResponseEntity.ok(transactions);
    }



}
