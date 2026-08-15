package com.zingo.integrations.mpesaintegration.dto;

import java.math.BigDecimal;

public record QrCodeRequest(String MerchantName, String RefNo, BigDecimal Amount,String TrxCode,String CPI,int Size) {

}
