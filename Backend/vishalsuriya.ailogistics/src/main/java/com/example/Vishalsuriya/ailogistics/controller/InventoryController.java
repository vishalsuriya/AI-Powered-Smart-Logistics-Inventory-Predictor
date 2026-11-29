package com.example.Vishalsuriya.ailogistics.controller;

import com.example.Vishalsuriya.ailogistics.dto.inventory.InventoryResponseDTO;
import com.example.Vishalsuriya.ailogistics.service.InventoryService;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(final InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponseDTO>> getAllInventories() {
        return ResponseEntity.ok(inventoryService.getAllInventories());
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<InventoryResponseDTO> getInventoryById(@PathVariable final Long inventoryId) {
        return ResponseEntity.ok(inventoryService.getInventoryById(inventoryId));
    }

    @GetMapping("/product/{productId}/warehouse/{warehouseId}")
    public ResponseEntity<InventoryResponseDTO> getInventoryByProductIdAndWarehouseId(
            @PathVariable final Long productId,
            @PathVariable final Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductIdAndWarehouseId(productId, warehouseId));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<InventoryResponseDTO>> getByProductId(@PathVariable final Long productId) {
        return ResponseEntity.ok(inventoryService.getByProductId(productId));
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<List<InventoryResponseDTO>> getByWarehouseId(@PathVariable final Long warehouseId) {
        return ResponseEntity.ok(inventoryService.getByWarehouseId(warehouseId));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponseDTO>> getLowStockInventories(@RequestParam @Min(0) final Integer threshold) {
        return ResponseEntity.ok(inventoryService.getLowStockInventories(threshold));
    }
}