package com.zingo.integrations.sasapayintegration.controller;

import com.zingo.integrations.sasapayintegration.model.Callback;
import com.zingo.integrations.sasapayintegration.model.Transaction;
import com.zingo.integrations.sasapayintegration.service.CallbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CallbackController {

    private final CallbackService callbackService;
    
    @PostMapping("/api/payutilities/callback-url")
    public ResponseEntity<Transaction> handleCallback(@RequestBody Callback callbackData) {
        Transaction transaction = callbackService.processCallback(callbackData);
        return ResponseEntity.ok(transaction);
    }
}
