package com.zingo.integrations.mpesaintegration.controller;

import com.zingo.integrations.mpesaintegration.dto.PaymentRequest;
import com.zingo.integrations.mpesaintegration.dto.StkPushQueryResponse;
import com.zingo.integrations.mpesaintegration.dto.StkPushResponse;
import com.zingo.integrations.mpesaintegration.dto.stkcallback.StkPushResultBody;
import com.zingo.integrations.mpesaintegration.service.MpesaAuthenticationService;
import com.zingo.integrations.mpesaintegration.service.MpesaExpressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/express-payment")
@RequiredArgsConstructor
@Slf4j
public class MpesaExpressController {
    private final MpesaExpressService mpesaExpressService;
    private final MpesaAuthenticationService mpesaAuthenticationService;


    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    StkPushResponse paymentRequest(@RequestBody PaymentRequest paymentRequest){
        log.info("=== CONTROLLER HIT - Request received ===");
        log.info("Body: {}", paymentRequest);
        return mpesaExpressService.paymentRequest(paymentRequest);
    }

    @PostMapping("callback")
    @ResponseStatus(HttpStatus.OK)
    void callback(@RequestBody StkPushResultBody stkPushResultBody){
        mpesaExpressService.stkpushResult(stkPushResultBody);
    }

    @PostMapping("query/{id}")
    @ResponseStatus(HttpStatus.OK)
    StkPushQueryResponse stkPushPaymentQuery(@PathVariable UUID id){
        return mpesaExpressService.stkPushPaymentQuery(id);
    }

}