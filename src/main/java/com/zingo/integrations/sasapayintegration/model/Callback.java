package com.zingo.integrations.sasapayintegration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.sql.Timestamp;

@Data
@Builder
public class Callback {
    @JsonProperty("ResultCode")
    private String resultCode;
    @JsonProperty("ResultDesc")
    private String resultDesc;
    @JsonProperty("MerchantReference")
    private String merchantReference;
    @JsonProperty("CheckoutRequestId")
    private String checkoutRequestId;
    @JsonProperty("MerchantCode")
    private String merchantCode;
    @JsonProperty("ServiceCode")
    private String serviceCode;
    @JsonProperty("NetworkCode")
    private String networkCode;
    @JsonProperty("ContactNumber")
    private String contactNumber;
    @JsonProperty("TransactionCode")
    private String transactionCode;
    @JsonProperty("SenderAccountNumber")
    private String senderAccountNumber;
    @JsonProperty("AccountNumber")
    private String accountNumber;
    @JsonProperty("Amount")
    private Double amount;
    @JsonProperty("Units")
    private String units;
    @JsonProperty("Pin")
    private String pin;
    @JsonProperty("TransTime")
    private Timestamp transTime;
}
