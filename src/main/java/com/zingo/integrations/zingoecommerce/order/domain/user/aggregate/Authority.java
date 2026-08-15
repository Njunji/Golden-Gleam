package com.zingo.integrations.zingoecommerce.order.domain.user.aggregate;

import com.zingo.integrations.zingoecommerce.order.domain.user.vo.AuthorityName;
import org.jilt.Builder;

@Builder
public class Authority {

    private final AuthorityName name;

    public Authority(AuthorityName name) {
        this.name = name;
    }

    public AuthorityName getName() {
        return name;
    }

    public String getAuthority() {
        return name != null ? name.name() : null;
    }
}