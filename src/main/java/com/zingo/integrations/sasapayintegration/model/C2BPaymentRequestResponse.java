package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class C2BPaymentRequestResponse {
    private Boolean status;
    private String detail;
    private Integer PaymentGateway;
    private String MerchantRequestID;
    private String CheckoutRequestID;
    private String TransactionReference;
    private String ResponseCode;
    private String ResponseDescription;
    private String CustomerMessage;
}