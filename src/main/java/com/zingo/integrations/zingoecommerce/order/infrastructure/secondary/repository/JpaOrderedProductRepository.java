package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.repository;

import com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity.OrderedProductEntity;
import com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity.OrderedProductEntityPk;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaOrderedProductRepository extends JpaRepository<OrderedProductEntity, OrderedProductEntityPk> {

}