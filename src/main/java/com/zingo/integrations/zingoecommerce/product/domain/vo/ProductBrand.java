package com.zingo.integrations.zingoecommerce.product.domain.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record ProductBrand(String value) {

    public ProductBrand {
        Assert.field("value", value).notNull().minLength(3);
    }
}
