package com.zingo.integrations.zingoecommerce.order.domain.order.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

import java.util.UUID;

public record ProductPublicId(UUID value) {

    public ProductPublicId {
        Assert.notNull("value", value);
    }
}
