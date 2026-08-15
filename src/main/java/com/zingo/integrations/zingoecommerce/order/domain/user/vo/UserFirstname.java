package com.zingo.integrations.zingoecommerce.order.domain.user.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record UserFirstname(String value) {

    public UserFirstname {
        Assert.field("value", value).maxLength(255);
    }
}