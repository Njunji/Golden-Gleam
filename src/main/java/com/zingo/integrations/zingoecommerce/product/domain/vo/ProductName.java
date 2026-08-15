package com.zingo.integrations.zingoecommerce.product.domain.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record ProductName(String value) {

    public ProductName {
        Assert.notNull("value", value);
        Assert.field("value", value).minLength(3).maxLength(256);
    }
}
