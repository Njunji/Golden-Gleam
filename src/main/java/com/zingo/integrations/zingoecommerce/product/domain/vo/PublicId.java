package com.zingo.integrations.zingoecommerce.product.domain.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

import java.util.UUID;

public record PublicId(UUID value) {

    public PublicId {
        Assert.notNull("value", value);
    }
}
