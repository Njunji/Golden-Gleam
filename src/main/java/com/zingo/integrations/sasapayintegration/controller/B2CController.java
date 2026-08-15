package com.zingo.integrations.sasapayintegration.controller;

import com.zingo.integrations.sasapayintegration.model.B2CRequest;
import com.zingo.integrations.sasapayintegration.model.B2CResponse;
import com.zingo.integrations.sasapayintegration.service.B2CService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payutilities/makepayment")
public class B2CController {

    private final B2CService b2CService;

    @PostMapping("/B2C")
    public ResponseEntity<B2CResponse> makeB2CPayment(@RequestBody B2CRequest b2cRequest) {
        return b2CService.makeB2CPayment(b2cRequest);
    }
}
