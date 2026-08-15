package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class PayUtilities {
    public String transactionReference;
    public String merchantCode;
    public String serviceCode;
    public String contactNumber;
    public String accountNumber;
    public String currencyCode;
    public int amount;
    public String callbackUrl;
}
