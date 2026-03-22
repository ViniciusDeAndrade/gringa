package com.toy.gringa.service;

import com.toy.gringa.dto.InventoryResponse;
import org.springframework.web.multipart.MultipartFile;

public interface InventoryService {
    InventoryResponse analyze(MultipartFile file);
}
