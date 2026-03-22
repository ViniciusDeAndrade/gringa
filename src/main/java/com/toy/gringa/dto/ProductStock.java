package com.toy.gringa.dto;

public record ProductStock(
        String productId,
        String productName,
        int quantity
) {}