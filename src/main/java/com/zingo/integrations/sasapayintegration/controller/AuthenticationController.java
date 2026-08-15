package com.zingo.integrations.sasapayintegration.controller;

import com.zingo.integrations.sasapayintegration.model.Authentication;
import com.zingo.integrations.sasapayintegration.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/payutilities/auth")
public class AuthenticationController {

    @Autowired
    private final AuthenticationService authenticationService;

    @GetMapping("/token")
    public ResponseEntity<Authentication> getToken() {
        return authenticationService.generateAccessToken();
    }
}
