package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.repository;

import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.Order;
import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.StripeSessionInformation;
import com.zingo.integrations.zingoecommerce.order.domain.order.repository.OrderRepository;
import com.zingo.integrations.zingoecommerce.order.domain.order.vo.OrderStatus;
import com.zingo.integrations.zingoecommerce.order.domain.user.vo.UserPublicId;
import com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity.OrderEntity;
import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SpringDataOrderRepository implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;
    private final JpaOrderedProductRepository jpaOrderedProductRepository;

    public SpringDataOrderRepository(JpaOrderRepository jpaOrderRepository,
                                     JpaOrderedProductRepository jpaOrderedProductRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
        this.jpaOrderedProductRepository = jpaOrderedProductRepository;
    }

    @Override
    public void save(Order order) {
        OrderEntity orderEntityToCreate = OrderEntity.from(order);
        OrderEntity orderSavedEntity = jpaOrderRepository.save(orderEntityToCreate);

        orderSavedEntity.getOrderedProducts()
                .forEach(orderedProductEntity -> orderedProductEntity.getId().setOrder(orderSavedEntity));
        jpaOrderedProductRepository.saveAll(orderSavedEntity.getOrderedProducts());
    }

    @Override
    public void updateStatusByPublicId(OrderStatus orderStatus, PublicId orderPublicId) {
        jpaOrderRepository.updateStatusByPublicId(orderStatus, orderPublicId.value());
    }

    @Override
    public Optional<Order> findByStripeSessionId(StripeSessionInformation stripeSessionInformation) {
        return jpaOrderRepository.findByStripeSessionId(stripeSessionInformation.stripeSessionId().value())
                .map(OrderEntity::toDomain);
    }

    @Override
    public Page<Order> findAllByUserPublicId(UserPublicId userPublicId, Pageable pageable) {
        return jpaOrderRepository.findAllByUserPublicId(userPublicId.value(), pageable)
                .map(OrderEntity::toDomain);
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        return jpaOrderRepository.findAll(pageable).map(OrderEntity::toDomain);
    }
}