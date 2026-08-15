package com.zingo.integrations.zingoecommerce.order.infrastructure.secondary.entity;

import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.Order;
import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.OrderBuilder;
import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.OrderedProduct;
import com.zingo.integrations.zingoecommerce.order.domain.order.vo.OrderStatus;
import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import com.zingo.integrations.zingoecommerce.shared.jpa.AbstractAuditingEntity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "order")
public class OrderEntity extends AbstractAuditingEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orderSequenceGenerator")
    @SequenceGenerator(name = "orderSequenceGenerator", sequenceName = "order_sequence", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true)
    private UUID publicId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Column(name = "stripe_session_id", nullable = false)
    private String stripeSessionId;

    @OneToMany(mappedBy = "id.order", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<OrderedProductEntity> orderedProducts = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_customer", nullable = false)
    private UserEntity user;

    protected OrderEntity() {
    }

    // ====================== Mapping Methods ======================

    public static OrderEntity from(Order order) {
        Set<OrderedProductEntity> orderedProductEntities = order.getOrderedProducts()
                .stream()
                .map(op -> OrderedProductEntity.from(op))
                .collect(Collectors.toSet());

        OrderEntity entity = new OrderEntity();
        entity.publicId = order.getPublicId().value();
        entity.status = order.getStatus();
        entity.stripeSessionId = order.getStripeId();
        entity.orderedProducts = orderedProductEntities;
        // Note: User should usually be set via repository, not here
        // entity.user = ...

        return entity;
    }

    public static Order toDomain(OrderEntity orderEntity) {
        Set<OrderedProduct> orderedProducts = orderEntity.getOrderedProducts().stream()
                .map(OrderedProductEntity::toDomain)
                .collect(Collectors.toSet());

        return OrderBuilder.order()
                .publicId(new PublicId(orderEntity.getPublicId()))
                .status(orderEntity.getStatus())
                .stripeId(orderEntity.getStripeSessionId())
                .user(orderEntity.getUser() != null ? orderEntity.getUser().toDomain() : null)  // ← FIXED
                .orderedProducts(orderedProducts.stream().toList())
                .build();
    }

    // ====================== Getters & Setters ======================

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public Set<OrderedProductEntity> getOrderedProducts() {
        return orderedProducts;
    }

    public void setOrderedProducts(Set<OrderedProductEntity> orderedProducts) {
        this.orderedProducts = orderedProducts;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderEntity order)) return false;
        return Objects.equals(publicId, order.publicId) &&
                status == order.status &&
                Objects.equals(stripeSessionId, order.stripeSessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(publicId, status, stripeSessionId);
    }
}