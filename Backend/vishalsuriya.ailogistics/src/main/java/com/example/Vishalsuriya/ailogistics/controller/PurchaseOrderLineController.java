package com.example.Vishalsuriya.ailogistics.controller;

import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineRequestDTO;
import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineResponseDTO;
import com.example.Vishalsuriya.ailogistics.service.PurchaseOrderLineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchaseOrderLines")
public class PurchaseOrderLineController {

    private final PurchaseOrderLineService purchaseOrderLineService;

    public PurchaseOrderLineController(
            final PurchaseOrderLineService purchaseOrderLineService) {

        this.purchaseOrderLineService = purchaseOrderLineService;
    }

    @GetMapping
    public ResponseEntity<List<PurchaseOrderLineResponseDTO>> getAllPurchaseOrderLines() {
        return ResponseEntity.ok(purchaseOrderLineService.getAllPurchaseOrderLines());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrderLineResponseDTO> getPurchaseOrderLineById(@PathVariable final Long id) {
        return ResponseEntity.ok(purchaseOrderLineService.getPurchaseOrderLineById(id));
    }

    @GetMapping("/header/{purchaseOrderHeaderId}/product/{productId}")
    public ResponseEntity<PurchaseOrderLineResponseDTO> getByPurchaseOrderHeaderIdAndProductId(
            @PathVariable final Long purchaseOrderHeaderId,
            @PathVariable final Long productId) {
        return ResponseEntity.ok(purchaseOrderLineService.getByPurchaseOrderHeaderIdAndProductId
                (purchaseOrderHeaderId, productId));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<PurchaseOrderLineResponseDTO>> getByProductId(@PathVariable final Long productId) {
        return ResponseEntity.ok(purchaseOrderLineService.getByProductId(productId));
    }

    @GetMapping("/header/{purchaseOrderHeaderId}")
    public ResponseEntity<List<PurchaseOrderLineResponseDTO>> getByPurchaseOrderHeaderId(
            @PathVariable final Long purchaseOrderHeaderId) {
        return ResponseEntity.ok(purchaseOrderLineService.getByPurchaseOrderHeaderId(purchaseOrderHeaderId));
    }

    @GetMapping("/exists/header/{purchaseOrderHeaderId}/product/{productId}")
    public ResponseEntity<Boolean> existsByPurchaseOrderHeaderIdAndProductId(
            @PathVariable final Long purchaseOrderHeaderId, @PathVariable final Long productId) {
        return ResponseEntity.ok(purchaseOrderLineService.existsByPurchaseOrderHeaderIdAndProductId(
                purchaseOrderHeaderId, productId));
    }

    @PostMapping
    public ResponseEntity<Void> addPurchaseOrderLine(@Valid @RequestBody final PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO) {
        purchaseOrderLineService.addPurchaseOrderLine(purchaseOrderLineRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updatePurchaseOrderLine(@PathVariable final Long id,
                                                        @Valid @RequestBody final PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO) {
        purchaseOrderLineService.updatePurchaseOrderLine(id, purchaseOrderLineRequestDTO);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePurchaseOrderLine(@PathVariable final Long id) {
        purchaseOrderLineService.deletePurchaseOrderLine(id);
        return ResponseEntity.noContent().build();
    }

}
