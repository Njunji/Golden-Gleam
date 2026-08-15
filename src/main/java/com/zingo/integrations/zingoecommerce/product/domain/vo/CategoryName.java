package com.zingo.integrations.zingoecommerce.product.domain.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record CategoryName(String value) {
    public CategoryName {
        Assert.field("value", value).notNull().minLength(3);
    }
}