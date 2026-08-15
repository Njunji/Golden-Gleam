package com.zingo.integrations.zingoecommerce.order.domain.order.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record OrderQuantity(long value) {

    public OrderQuantity {
        Assert.field("value", value).positive();

    }
}
