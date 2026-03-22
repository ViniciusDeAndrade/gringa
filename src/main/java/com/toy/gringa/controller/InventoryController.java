package com.toy.gringa.controller;

import com.toy.gringa.dto.InventoryResponse;
import com.toy.gringa.service.InventoryService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping(
            value = "/analyze-inventory",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public InventoryResponse analyzeInventory(
            @RequestParam("file") MultipartFile file
    ) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("CSV file is required");
        }

        return inventoryService.analyze(file);
    }
}
