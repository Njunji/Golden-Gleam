package com.zingo.integrations.zingoecommerce.order.domain.order.aggregate;

import com.zingo.integrations.zingoecommerce.order.domain.order.vo.StripeSessionId;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserAddressToUpdate;
import org.jilt.Builder;

import java.util.List;

@Builder
public record StripeSessionInformation(StripeSessionId stripeSessionId,
                                       UserAddressToUpdate userAddress,
                                       List<OrderProductQuantity> orderProductQuantity) {
}