package com.zingo.integrations.sasapayintegration.model;

import lombok.Data;

@Data
public class B2CResponse {
    public boolean status;
    public String detail;
    public String B2CRequestID;
    public String ConversationID;
    public String OriginatorConversationID;
    public int ResponseCode;
    public String ResponseDescription;
}
