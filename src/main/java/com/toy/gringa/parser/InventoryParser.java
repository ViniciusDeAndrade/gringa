package com.toy.gringa.parser;

import com.toy.gringa.model.InventoryMovement;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface InventoryParser {
    List<InventoryMovement> parse(MultipartFile file);
}
