package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader.PurchaseOrderHeaderRequestDTO;
import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader.PurchaseOrderHeaderResponseDTO;
import com.example.Vishalsuriya.ailogistics.model.PurchaseOrderStatus;

import java.util.List;

public interface PurchaseOrderHeaderService {

    List<PurchaseOrderHeaderResponseDTO> getAllPurchaseOrderHeaders();

    PurchaseOrderHeaderResponseDTO getPurchaseOrderHeaderById(Long id);

    PurchaseOrderHeaderResponseDTO getPurchaseOrderHeaderByTrxNumber(String trxNumber);

    List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByVendorId(Long vendorId);

    List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByWarehouseId(Long warehouseId);

    List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByStatus(
            PurchaseOrderStatus status
    );

    void addPurchaseOrderHeader(PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO);

    void updatePurchaseOrderHeader(Long id, PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO);

    void approvePurchaseOrder(Long id);

    void cancelPurchaseOrder(Long id);

    void deletePurchaseOrderHeader(Long id);

    void updatePurchaseOrderReceivingStatus(Long purchaseOrderId);
}