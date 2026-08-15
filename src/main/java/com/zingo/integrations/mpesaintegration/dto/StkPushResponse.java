package com.zingo.integrations.mpesaintegration.dto;

public record StkPushResponse(String MerchantRequestID,String CheckoutRequestID,int ResponseCode,String ResponseDescription,String CustomerMessage) {

}
