package com.zingo.integrations.zingoecommerce.order.domain.user.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

import java.util.UUID;

public record UserPublicId(UUID value) {

    public UserPublicId {
        Assert.notNull("value", value);
    }
}
