package com.toy.gringa.parser;

import com.toy.gringa.model.InventoryMovement;
import com.toy.gringa.model.MovementType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvInventoryParser implements InventoryParser{

    public List<InventoryMovement> parse(MultipartFile file) {

        List<InventoryMovement> movements = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            String line;
            boolean headerSkipped = false;

            while ((line = reader.readLine()) != null) {

                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }

                try {

                    String[] columns = line.split(",");

                    if (columns.length != 5) {
                        continue;
                    }

                    long timestamp = Long.parseLong(columns[0].trim());

                    String productId = columns[1].trim();
                    String productName = columns[2].trim();

                    MovementType type = MovementType.valueOf(
                            columns[3].trim().toUpperCase()
                    );

                    int quantity = Integer.parseInt(columns[4].trim());

                    if (quantity <= 0) {
                        continue;
                    }

                    movements.add(
                            new InventoryMovement(
                                    timestamp,
                                    productId,
                                    productName,
                                    type,
                                    quantity
                            )
                    );

                } catch (Exception e) {
                    // skip invalid row
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error reading CSV file", e);
        }

        return movements;
    }
}