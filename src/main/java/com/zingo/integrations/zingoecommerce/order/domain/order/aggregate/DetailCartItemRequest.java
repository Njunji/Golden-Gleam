package com.zingo.integrations.zingoecommerce.order.domain.order.aggregate;

import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import org.jilt.Builder;

@Builder
public record DetailCartItemRequest(PublicId productId, long quantity) {
}