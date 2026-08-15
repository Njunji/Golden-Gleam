package com.zingo.integrations.mpesaintegration.config;

import com.zingo.integrations.mpesaintegration.http.MpesaClient;
import com.zingo.integrations.mpesaintegration.service.MpesaAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import reactor.core.publisher.Mono;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class MpesaClientConfig {
    private final MpesaAuthenticationService mpesaAuthenticationService;

    @Value("${app.integrations.mpesa.domain}")
    private String domain;

    @Bean
    MpesaClient mpesaClient(){
        WebClient webClient = WebClient.builder()
                .baseUrl(domain)
                .defaultHeader("Authorization",mpesaAuthenticationService.bearerString())
                .build();

        //HttpServiceProxyFactory factory = HttpServiceProxyFactory.builder(WebClientAdapter.forClient(webClient)).build();

        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(WebClientAdapter.create(webClient))
                .build();

        return factory.createClient(MpesaClient.class);
    }
}
