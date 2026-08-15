package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class BillData {
    public String accountNumber;
    public String serviceCode;
    public String dueDate;
    public String dueAmount;
    public String currency;
    public String customerName;
}
