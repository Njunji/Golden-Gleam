package com.zingo.integrations.zingoecommerce.product.domain.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record ProductDescription(String value) {

    public ProductDescription {
        Assert.field("value", value).notNull().minLength(10);
    }
}
