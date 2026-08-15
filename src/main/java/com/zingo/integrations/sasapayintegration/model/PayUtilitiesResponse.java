package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class PayUtilitiesResponse {

    private Boolean status;
    private String detail;
    private String merchantReference;
    private String checkoutRequestId;

}
