package com.zingo.integrations.mpesaintegration.service;

import com.zingo.integrations.mpesaintegration.dto.*;
import com.zingo.integrations.mpesaintegration.dto.stkcallback.StkPushResultBody;
import com.zingo.integrations.mpesaintegration.entity.MpesaExpress;
import com.zingo.integrations.mpesaintegration.http.MpesaClient;
import com.zingo.integrations.mpesaintegration.repository.MpesaExpressRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MpesaExpressService {
    private final MpesaClient mpesaClient;
    private final MpesaExpressRepository mpesaExpressRepository;
    private final MpesaAuthenticationService mpesaAuthenticationService;


    @Value("${app.integrations.mpesa.express.shortCode}")
    private String shortCode;
    @Value("${app.integrations.mpesa.pass-key}")
    private String passKey;

    public StkPushResponse paymentRequest(PaymentRequest paymentRequest){
        log.info("=== STK PUSH REQUEST RECEIVED ===");
        log.info("Phone: {}, Amount: {}, Callback: {}", paymentRequest.phoneNumber(), paymentRequest.amount(), paymentRequest.callbackUrl());

        String timestamp = timestamp();
        String password = password(timestamp);
        StkPushPayload stkPushPayload = StkPushPayload.builder()
                .AccountReference(paymentRequest.accountReference())
                .TransactionType("CustomerBuyGoodsOnline")
                .Amount(paymentRequest.amount())
                .PhoneNumber(paymentRequest.phoneNumber())
                .TransactionDesc(paymentRequest.transactionDescription())
                .Password(password)
                .PartyA(paymentRequest.phoneNumber())
                .PartyB("4311926")
                .CallBackURL(paymentRequest.callbackUrl())
                .Timestamp(timestamp)
                .BusinessShortCode(shortCode)
                .build();
        log.info(stkPushPayload.toString());

        StkPushResponse stkPushResponse = mpesaClient.mpesaExpress(stkPushPayload);


        //we record request on the db
        MpesaExpress model = new MpesaExpress();
        BeanUtils.copyProperties(stkPushPayload,model);
        model.setResponseCode(stkPushResponse.ResponseCode());
        model.setResponseDescription(stkPushResponse.ResponseDescription());
        model.setCustomerMessage(stkPushResponse.CustomerMessage());
        model.setMerchantRequestId(stkPushResponse.MerchantRequestID());
        model.setCheckoutRequestId(stkPushResponse.CheckoutRequestID());

        mpesaExpressRepository.save(model);
        return stkPushResponse;
    }


    private String timestamp(){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        Date currentDate = new Date();
        return dateFormat.format(currentDate);
    }
    private String password(String timestamp){
        return Base64.getEncoder().encodeToString((shortCode + passKey + timestamp).getBytes());
    }

    public void stkpushResult(StkPushResultBody stkPushResultBody) {
        log.info(stkPushResultBody.toString());
        String checkoutRequestId = stkPushResultBody.Body().stkCallback().CheckoutRequestID();
        String merchantRequestID = stkPushResultBody.Body().stkCallback().MerchantRequestID();
        String resultCode = stkPushResultBody.Body().stkCallback().ResultCode();
        String resultDesc = stkPushResultBody.Body().stkCallback().ResultDesc();
        mpesaExpressRepository.findByCheckoutRequestIdAndMerchantRequestId(checkoutRequestId,merchantRequestID)
                .ifPresent(mpesaExpress -> {
                    mpesaExpress.setResultCode(resultCode);
                    mpesaExpress.setResultDescription(resultDesc);
                    mpesaExpressRepository.save(mpesaExpress);
                });
    }

    public StkPushQueryResponse stkPushPaymentQuery(UUID id){
        return mpesaExpressRepository.findById(id)
                .map(mpesaExpress -> {

                    String timestamp = timestamp();
                    String password = password(timestamp);
                    StkPushQuery stkPushQuery = StkPushQuery.builder()
                            .Timestamp(timestamp)
                            .Password(password)
                            .CheckoutRequestID(mpesaExpress.getCheckoutRequestId())
                            .BusinessShortCode(shortCode)
                            .build();
                    StkPushQueryResponse stkPushQueryResponse = mpesaClient.mpesaExpressQuery(stkPushQuery);
                    mpesaExpress.setResultCode(stkPushQueryResponse.ResultCode());
                    mpesaExpress.setResultDescription(stkPushQueryResponse.ResultDesc());
                    mpesaExpressRepository.save(mpesaExpress);
                    return stkPushQueryResponse;
                })
                .orElseThrow(()->new EntityNotFoundException("Transaction not found"));
    }
}