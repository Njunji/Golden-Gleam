package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class B2CRequest {
    public String MerchantCode;
    public String MerchantTransactionReference;
    public Double Amount;
    public String Currency;
    public String ReceiverNumber;
    public String Channel;
    public String Reason;
    public String CallBackURL;
}
