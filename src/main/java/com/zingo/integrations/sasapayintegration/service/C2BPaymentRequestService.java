package com.zingo.integrations.sasapayintegration.service;

import com.zingo.integrations.sasapayintegration.model.C2BPaymentRequest;
import com.zingo.integrations.sasapayintegration.model.C2BPaymentRequestResponse;
import com.zingo.integrations.sasapayintegration.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class C2BPaymentRequestService {

    private final AuthenticationService authenticationService;
    private final TransactionRepository transactionRepository;

    @Value("${utilities.C2B-Request-endpoint}")
    private String C2BPaymentRequestEndpoint;

    public ResponseEntity<C2BPaymentRequestResponse> makeC2BPaymentRequest(C2BPaymentRequest request) {
        String accessToken = authenticationService.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<C2BPaymentRequest> entity = new HttpEntity<>(request, headers);

        log.info("Sending request to endpoint: {}", C2BPaymentRequestEndpoint);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<C2BPaymentRequestResponse> response = restTemplate.exchange(
                    C2BPaymentRequestEndpoint,
                    HttpMethod.POST,
                    entity,
                    C2BPaymentRequestResponse.class);

            // Log the response details individually
            C2BPaymentRequestResponse responseBody = response.getBody();
            assert responseBody != null;
            log.info("Response back from C2BPaymentRequest Response - Status: {},Detail: {},PaymentGateway: {},MerchantRequestID: {}, CheckoutRequestID:{}," +
                            "TransactionReference:{},ResponseCode:{},ResponseDescription:{}, CustomerMessage: {}",
                    responseBody.getStatus(),
                    responseBody.getDetail(),
                    responseBody.getPaymentGateway(),
                    responseBody.getMerchantRequestID(),
                    responseBody.getCheckoutRequestID(),
                    responseBody.getTransactionReference(),
                    responseBody.getResponseCode(),
                    responseBody.getResponseDescription(),
                    responseBody.getCustomerMessage()
            );


            return ResponseEntity.status(response.getStatusCode()).body(responseBody);

        } catch (HttpClientErrorException.Unauthorized e) {
            authenticationService.generateAndSetAccessToken();
            // Retry the request after refreshing the access token
            return makeC2BPaymentRequest(request);
        } catch (HttpClientErrorException e) {
            log.error("HTTP error: {}", e.getMessage());
            log.error("Response HTTP error from sasapay: {}", e.getResponseBodyAsString());

            /*String reason = "";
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
            transactionRepository.save(transaction);*/

            // Create a response with status and detail
            C2BPaymentRequestResponse httpResponse = new C2BPaymentRequestResponse();
            httpResponse.setStatus(false);
            httpResponse.setDetail(e.getResponseBodyAsString());


            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(httpResponse);
        } catch (Exception e) {
            log.error("Exception occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
