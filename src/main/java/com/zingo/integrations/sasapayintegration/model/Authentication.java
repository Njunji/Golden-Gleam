package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class Authentication {

    public Boolean status;
    public String detail;
    public String access_token;
    public  int expires_in;
    public String token_type;
    public String scope;


}
