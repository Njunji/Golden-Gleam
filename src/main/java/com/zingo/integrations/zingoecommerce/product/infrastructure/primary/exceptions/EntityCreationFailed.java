package com.zingo.integrations.zingoecommerce.product.infrastructure.primary.exceptions;

public class EntityCreationFailed extends RuntimeException {
    public EntityCreationFailed(String message) {
        super(message);
    }
}
