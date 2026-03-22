package com.toy.gringa.dto;


import java.util.List;

public record InventoryResponse(
        List<ProductStock> stock,
        List<ProductStock> lowStock,
        List<Anomaly> anomalies
) {

}
