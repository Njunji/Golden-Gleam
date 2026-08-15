package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class C2BPaymentRequest {
    private String MerchantCode;
    private String NetworkCode;
    private Integer TransactionFee;
    private String PhoneNumber;
    private String TransactionDesc;
    private String AccountReference;
    private String Currency;
    private String Amount;
    private String CallBackURL;
}
