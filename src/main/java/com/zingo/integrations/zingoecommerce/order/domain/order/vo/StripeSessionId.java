package com.zingo.integrations.zingoecommerce.order.domain.order.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record StripeSessionId(String value) {

    public StripeSessionId {
        Assert.notNull("value", value);
    }
}
