package com.toy.gringa.model;

public record InventoryMovement(
        long timestamp,
        String productId,
        String productName,
        MovementType type,
        int quantity
) {
    public boolean isInMovement() {
        return this.type.equals(MovementType.IN);
    }

    public boolean isLowMovement() {
        return quantity < 10;
    }
}

