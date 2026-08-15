package com.zingo.integrations.mpesaintegration.dto.stkcallback;

public record StkCallback(String MerchantRequestID,String CheckoutRequestID,String ResultCode,String ResultDesc) {
}
