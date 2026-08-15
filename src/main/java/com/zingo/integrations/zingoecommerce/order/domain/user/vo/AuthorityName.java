package com.zingo.integrations.zingoecommerce.order.domain.user.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record AuthorityName(String name) {

    public AuthorityName {
        Assert.field("name", name).notNull();
    }
}
