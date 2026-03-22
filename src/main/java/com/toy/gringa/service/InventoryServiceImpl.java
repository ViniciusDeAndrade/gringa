package com.toy.gringa.service;

import com.toy.gringa.dto.Anomaly;
import com.toy.gringa.dto.InventoryResponse;
import com.toy.gringa.dto.ProductStock;
import com.toy.gringa.model.InventoryMovement;
import com.toy.gringa.model.MovementType;
import com.toy.gringa.parser.InventoryParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryParser inventoryParser;

    public InventoryServiceImpl (InventoryParser inventoryParser) {
        this.inventoryParser = inventoryParser;
    }

    @Override
    public InventoryResponse analyze(MultipartFile file) {
        List<InventoryMovement> csvRows = this.sortByTimestamp(this.inventoryParser.parse(file));
        return this.buildInventoryResponse(csvRows);
    }

    private InventoryResponse buildInventoryResponse(List<InventoryMovement> csvRows) {
        Map<String, ProductStock> stock = new HashMap<>();
        Map<String, ProductStock> lowStock = new HashMap<>();
        Map<String, Anomaly> anomalies = new HashMap<>();

        for (InventoryMovement movement: csvRows) {
            if (anomalies.containsKey(movement.productId())) continue;

            if (movement.isInMovement()) {
                if (stock.containsKey(movement.productId())) {
                    var product = stock.get(movement.productId());
                    product = new ProductStock(product.productId(), product.productName(), product.quantity() + movement.quantity());
                    stock.put(product.productId(), product);
                    continue;
                }

                if (lowStock.containsKey(movement.productId())) {
                    var product = lowStock.get(movement.productId());
                    int newQuantity = product.quantity() + movement.quantity();
                    if (newQuantity < 10) {
                        lowStock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), newQuantity));
                    } else {
                        stock.put(product.productId(), new ProductStock(movement.productId(), movement.productName(), newQuantity));
                        lowStock.remove(product.productId());
                    }
                    continue;
                }

                if (movement.isLowMovement()) {
                    lowStock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), movement.quantity()));
                } else {
                    stock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), movement.quantity()));
                }

            } else {
                if (stock.containsKey(movement.productId())) {
                    var product = stock.get(movement.productId());
                    int sum = product.quantity() - movement.quantity();
                    if (sum < 0) {
                        anomalies.put(movement.productId(), new Anomaly(movement.productId(), movement.productName(), "Stock went negative"));
                        continue;
                    }
                    if (sum < 10) {
                        lowStock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), sum));
                        stock.remove(movement.productId());
                        continue;
                    }
                    stock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), sum));
                }

                if (lowStock.containsKey(movement.productId())) {
                    var product = lowStock.get(movement.productId());
                    int sum = product.quantity() - movement.quantity();

                    if (sum < 0) {
                        anomalies.put(movement.productId(), new Anomaly(movement.productId(), movement.productName(), "Stock went negative"));
                        continue;
                    }

                    if (sum < 10) {
                        lowStock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), sum));
                    } else {
                        lowStock.remove(movement.productId());
                        stock.put(movement.productId(), new ProductStock(movement.productId(), movement.productName(), sum));
                    }
                }

            }

        }

        return new InventoryResponse(
                stock.values().stream().toList(),
                lowStock.values().stream().toList(),
                anomalies.values().stream().toList()
        );
    }


    private List<InventoryMovement> sortByTimestamp(List<InventoryMovement> rows) {
        return rows.stream()
                .sorted(Comparator.comparingLong(InventoryMovement::timestamp))
                .toList();
    }
}
