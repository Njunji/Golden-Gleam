package com.zingo.integrations.zingoecommerce.order.domain.user.vo;


import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record UserLastname(String value) {

    public UserLastname {
        Assert.field("value", value).maxLength(255);
    }
}
