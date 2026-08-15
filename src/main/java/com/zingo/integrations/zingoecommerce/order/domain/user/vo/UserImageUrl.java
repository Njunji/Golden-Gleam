package com.zingo.integrations.zingoecommerce.order.domain.user.vo;


import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record UserImageUrl(String value) {

    public UserImageUrl {
        Assert.field("value", value).maxLength(1000);
    }
}
