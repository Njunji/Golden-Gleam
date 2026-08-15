package com.zingo.integrations.sasapayintegration.service;

import com.zingo.integrations.sasapayintegration.model.QueryBillRequest;
import com.zingo.integrations.sasapayintegration.model.QueryBillResponse;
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
public class QueryBillService {

    @Value("${utilities.bill-query-endpoint}")
    private String billQueryEndpoint;

    private final AuthenticationService authenticationService;


    public ResponseEntity<QueryBillResponse> queryBill(QueryBillRequest request) {
        String accessToken = authenticationService.getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<QueryBillRequest> entity = new HttpEntity<>(request, headers);

        log.info("Query Bill Sending request to endpoint: " + billQueryEndpoint);

        RestTemplate restTemplate = new RestTemplate();
        try {
        ResponseEntity<QueryBillResponse> responseEntity = restTemplate.exchange(
                billQueryEndpoint,
                HttpMethod.POST,
                entity,
                QueryBillResponse.class);

        log.info("Query bill Response back from sasaPay: " + responseEntity.getBody());
        return ResponseEntity.status(responseEntity.getStatusCode()).body(responseEntity.getBody());
        } catch (HttpClientErrorException.Unauthorized e) {
            log.error("Unauthorized error: " + e.getMessage());
            log.error("Query Bill Unauthorized error from sasapay: " + e.getResponseBodyAsString());

            QueryBillResponse errorResponse = new QueryBillResponse();
            errorResponse.setStatus(false);
            errorResponse.setDetail(e.getResponseBodyAsString());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        catch (HttpClientErrorException e) {
            log.error("HTTP error: " + e.getMessage());
            log.error("Query Bill HTTP error from sasapay: " + e.getResponseBodyAsString());

            QueryBillResponse httpResponse = new QueryBillResponse();
            httpResponse.setStatus(false);
            httpResponse.setDetail(e.getResponseBodyAsString());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(httpResponse);
        }catch (Exception e) {
            log.error("Query Exception occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
