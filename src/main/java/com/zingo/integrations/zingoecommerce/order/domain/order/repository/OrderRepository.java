package com.zingo.integrations.zingoecommerce.order.domain.order.repository;

import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.Order;
import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.StripeSessionInformation;
import com.zingo.integrations.zingoecommerce.order.domain.order.vo.OrderStatus;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPublicId;
import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {

    void save(Order order);

    void updateStatusByPublicId(OrderStatus orderStatus, PublicId orderPublicId);

    Optional<Order> findByStripeSessionId(StripeSessionInformation stripeSessionInformation);

    Page<Order> findAllByUserPublicId(UserPublicId userPublicId, Pageable pageable);

    Page<Order> findAll(Pageable pageable);

}
