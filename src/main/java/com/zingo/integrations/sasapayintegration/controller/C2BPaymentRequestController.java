package com.zingo.integrations.sasapayintegration.controller;


import com.zingo.integrations.sasapayintegration.model.C2BPaymentRequest;
import com.zingo.integrations.sasapayintegration.model.C2BPaymentRequestResponse;
import com.zingo.integrations.sasapayintegration.service.C2BPaymentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payutilities/C2B")
public class C2BPaymentRequestController {

    private final C2BPaymentRequestService c2BPaymentRequestService;

    @PostMapping("/PaymentRequest")
    public ResponseEntity<C2BPaymentRequestResponse> makeC2BPaymentRequest(@RequestBody C2BPaymentRequest c2BPaymentRequest) {
        return c2BPaymentRequestService.makeC2BPaymentRequest(c2BPaymentRequest);
    }
}
