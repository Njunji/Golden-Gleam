package com.zingo.integrations.sasapayintegration.controller;

import com.zingo.integrations.sasapayintegration.model.PayUtilities;
import com.zingo.integrations.sasapayintegration.model.PayUtilitiesResponse;
import com.zingo.integrations.sasapayintegration.model.Transaction;
import com.zingo.integrations.sasapayintegration.service.PayUtilitiesService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payutilities")
public class PayUtilitiesController {

    private final PayUtilitiesService payUtilitiesService;
    private final HttpServletRequest request;

    @PostMapping("/makepayment")
    public ResponseEntity<PayUtilitiesResponse> makePayment(@RequestBody PayUtilities request) {
        return payUtilitiesService.makeUtilityPayment(request);
    }
    @GetMapping("/failedTransactions")
    public ResponseEntity<?> getAllFailedTransactions() {
        ResponseEntity<List<Transaction>> responseEntity = payUtilitiesService.fetchTransactions();
        if (responseEntity.getStatusCode() == HttpStatus.OK) {
            List<Transaction> transactions = responseEntity.getBody();
            return ResponseEntity.ok(transactions);
        } else {
            return responseEntity;
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return payUtilitiesService.fetchTransactions();
    }


}

