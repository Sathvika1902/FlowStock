package com.flowstock.inventory.controller;

import com.flowstock.inventory.model.InventoryItem;
import com.flowstock.inventory.service.InventoryService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /** Reads stock through the Redis cache. */
    @GetMapping("/{productId}")
    public ResponseEntity<?> getStock(@PathVariable String productId) {
        Integer stock = inventoryService.getStock(productId);
        return stock == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(Map.of("productId", productId, "stock", stock));
    }

    @GetMapping
    public List<InventoryItem> getAll() {
        return inventoryService.getAll();
    }

    /** Seed or adjust stock for a product. */
    @PostMapping
    public InventoryItem upsert(@RequestBody @jakarta.validation.Valid UpsertRequest req) {
        return inventoryService.upsertItem(req.getProductId(), req.getStock());
    }

    @Data
    public static class UpsertRequest {
        @NotBlank
        private String productId;
        @Min(0)
        private int stock;
    }
}
