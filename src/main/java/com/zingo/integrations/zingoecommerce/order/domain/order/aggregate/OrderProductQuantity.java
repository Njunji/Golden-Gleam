package com.zingo.integrations.zingoecommerce.order.domain.order.aggregate;

import com.zingo.integrations.zingoecommerce.order.domain.order.vo.OrderQuantity;
import com.zingo.integrations.zingoecommerce.order.domain.order.vo.ProductPublicId;
import org.jilt.Builder;

@Builder
public record OrderProductQuantity(OrderQuantity quantity, ProductPublicId productPublicId) {
}
