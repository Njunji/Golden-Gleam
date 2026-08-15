package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class QueryBillRequest {
    public String serviceCode;
    public String customerMobile;
    public String accountNumber;
}
