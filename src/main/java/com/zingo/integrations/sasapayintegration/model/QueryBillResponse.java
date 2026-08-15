package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class QueryBillResponse {
    public boolean status;
    public String detail;
    public BillData data;
}
