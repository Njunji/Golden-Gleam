package com.zingo.integrations.zingoecommerce.order.domain.user.vo;

import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;

public record UserPhoneNumber(String value) {
    public UserPhoneNumber {
        Assert.notBlank("phoneNumber", value);
        // Add E.164 validation later if needed: ^\+[1-9]\d{1,14}$
    }
}