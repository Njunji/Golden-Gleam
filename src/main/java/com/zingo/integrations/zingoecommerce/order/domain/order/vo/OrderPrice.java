package com.zingo.integrations.zingoecommerce.order.domain.order.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record OrderPrice(double value) {

    public OrderPrice {
        Assert.field("value", value).strictlyPositive();
    }
}
