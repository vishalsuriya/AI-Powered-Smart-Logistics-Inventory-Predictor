package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineRequestDTO;
import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineResponseDTO;

import java.util.List;

public interface PurchaseOrderLineService {

    List<PurchaseOrderLineResponseDTO> getAllPurchaseOrderLines();

    PurchaseOrderLineResponseDTO getPurchaseOrderLineById(Long id);

    PurchaseOrderLineResponseDTO getByPurchaseOrderHeaderIdAndProductId(
            Long purchaseOrderHeaderId,
            Long productId
    );

    List<PurchaseOrderLineResponseDTO> getByProductId(Long productId);

    List<PurchaseOrderLineResponseDTO> getByPurchaseOrderHeaderId(
            Long purchaseOrderHeaderId
    );

    void addPurchaseOrderLine(PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO);

    void updatePurchaseOrderLine(
            Long id,
            PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO
    );

    void deletePurchaseOrderLine(Long id);

    boolean existsByPurchaseOrderHeaderIdAndProductId(
            Long purchaseOrderHeaderId,
            Long productId
    );
}