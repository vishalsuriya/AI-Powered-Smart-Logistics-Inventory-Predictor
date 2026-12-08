package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader.PurchaseOrderHeaderRequestDTO;
import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader.PurchaseOrderHeaderResponseDTO;
import com.example.Vishalsuriya.ailogistics.model.*;
import com.example.Vishalsuriya.ailogistics.repository.PurchaseOrderHeaderRepository;
import com.example.Vishalsuriya.ailogistics.repository.VendorRepository;
import com.example.Vishalsuriya.ailogistics.repository.WarehouseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PurchaseOrderHeaderServiceImpl implements PurchaseOrderHeaderService {

    private final PurchaseOrderHeaderRepository purchaseOrderHeaderRepo;
    private final VendorRepository vendorRepo;
    private final WarehouseRepository warehouseRepo;


    public PurchaseOrderHeaderServiceImpl(final PurchaseOrderHeaderRepository purchaseOrderHeaderRepository,
                                          final VendorRepository vendorRepository,
                                          final WarehouseRepository warehouseRepository) {
        this.purchaseOrderHeaderRepo = purchaseOrderHeaderRepository;
        this.vendorRepo = vendorRepository;
        this.warehouseRepo = warehouseRepository;
    }

    private PurchaseOrderHeaderResponseDTO mapToResponseDTO(final PurchaseOrderHeader purchaseOrderHeader) {
        return new PurchaseOrderHeaderResponseDTO(
                purchaseOrderHeader.getId(),
                purchaseOrderHeader.getTrxNumber(),
                purchaseOrderHeader.getVendor().getId(),
                purchaseOrderHeader.getWarehouse().getId(),
                purchaseOrderHeader.getStatus(),
                purchaseOrderHeader.getTotalAmount(),
                purchaseOrderHeader.getRemarks(),
                purchaseOrderHeader.getOrderDate(),
                purchaseOrderHeader.getExpectedDeliveryDate()
        );
    }

    private List<PurchaseOrderHeaderResponseDTO> mapToResponseDTOList(final List<PurchaseOrderHeader> purchaseOrderHeaderList) {
        final List<PurchaseOrderHeaderResponseDTO> purchaseOrderHeaderResponseDTOList = new ArrayList<>();
        for (final PurchaseOrderHeader purchaseOrderHeader : purchaseOrderHeaderList) {
            purchaseOrderHeaderResponseDTOList.add(mapToResponseDTO(purchaseOrderHeader));
        }
        return purchaseOrderHeaderResponseDTOList;
    }
    @Override
    public List<PurchaseOrderHeaderResponseDTO> getAllPurchaseOrderHeaders() {
        final List<PurchaseOrderHeader> purchaseOrderHeaderList = purchaseOrderHeaderRepo.findAll();
        return mapToResponseDTOList(purchaseOrderHeaderList);
    }

    @Override
    public PurchaseOrderHeaderResponseDTO getPurchaseOrderHeaderById(final Long id) {
        final PurchaseOrderHeader poHeader = purchaseOrderHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase order not found with ID: " + id));
        return mapToResponseDTO(poHeader);
    }

    @Override
    public PurchaseOrderHeaderResponseDTO getPurchaseOrderHeaderByTrxNumber(final String trxNumber) {
        final PurchaseOrderHeader poHeader = purchaseOrderHeaderRepo.findByTrxNumber(trxNumber)
                .orElseThrow(() -> new EntityNotFoundException("Purchase order not found by trxNumber: " + trxNumber));
        return mapToResponseDTO(poHeader);
    }

    @Override
    public List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByVendorId(final Long vendorId) {
        final List<PurchaseOrderHeader> poHeaderList = purchaseOrderHeaderRepo.findByVendorId(vendorId);
        return mapToResponseDTOList(poHeaderList);
    }

    @Override
    public List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByWarehouseId(final Long warehouseId) {
        final List<PurchaseOrderHeader> poHeaderList = purchaseOrderHeaderRepo.findByWarehouseId(warehouseId);
        return mapToResponseDTOList(poHeaderList);
    }

    @Override
    public List<PurchaseOrderHeaderResponseDTO> getPurchaseOrderHeadersByStatus(final PurchaseOrderStatus status) {
        final List<PurchaseOrderHeader> poHeaderList = purchaseOrderHeaderRepo.findByStatus(status);
        return mapToResponseDTOList(poHeaderList);
    }

    @Override
    public void addPurchaseOrderHeader(final PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO) {
        validateForCreate(purchaseOrderHeaderRequestDTO);
        final Vendor vendor = vendorRepo.findById(purchaseOrderHeaderRequestDTO.getVendorId()).
                orElseThrow(() -> new EntityNotFoundException("Vendor not found with ID." + purchaseOrderHeaderRequestDTO.getVendorId()));
        final Warehouse warehouse = warehouseRepo.findById(purchaseOrderHeaderRequestDTO.getWarehouseId()).
                orElseThrow(() -> new EntityNotFoundException("Warehouse not found with ID." + purchaseOrderHeaderRequestDTO.getWarehouseId()));
        final LocalDate effectiveOrderDate = purchaseOrderHeaderRequestDTO.getOrderDate() != null
                ? purchaseOrderHeaderRequestDTO.getOrderDate()
                : LocalDate.now();
        validateEffectiveDates(effectiveOrderDate, purchaseOrderHeaderRequestDTO.getExpectedDeliveryDate());
        final PurchaseOrderHeader purchaseOrderHeader = new PurchaseOrderHeader();
        purchaseOrderHeader.setVendor(vendor);
        purchaseOrderHeader.setWarehouse(warehouse);
        purchaseOrderHeader.setTrxNumber("TEMP-" + UUID.randomUUID());
        purchaseOrderHeader.setStatus(PurchaseOrderStatus.DRAFT);
        purchaseOrderHeader.setOrderDate(effectiveOrderDate);
        purchaseOrderHeader.setExpectedDeliveryDate(purchaseOrderHeaderRequestDTO.getExpectedDeliveryDate());
        purchaseOrderHeader.setRemarks(purchaseOrderHeaderRequestDTO.getRemarks());
        final PurchaseOrderHeader existingPoHeader = purchaseOrderHeaderRepo.save(purchaseOrderHeader);
        final int year = java.time.LocalDate.now().getYear();
        final String trxNumber = String.format("PO-%d-%03d", year, existingPoHeader.getId());
        existingPoHeader.setTrxNumber(trxNumber);
        purchaseOrderHeaderRepo.save(existingPoHeader);
    }

    @Override
    public void updatePurchaseOrderHeader(final Long id, final PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO) {
        final PurchaseOrderHeader existingPO = findPoHeaderById(id);
        if (existingPO.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only purchase orders in DRAFT status can be updated.");
        }
        validateForeignKeys(purchaseOrderHeaderRequestDTO);
        final LocalDate effectiveOrderDate = purchaseOrderHeaderRequestDTO.getOrderDate() != null
                ? purchaseOrderHeaderRequestDTO.getOrderDate()
                : existingPO.getOrderDate();
        final LocalDate effectiveDeliveryDate = purchaseOrderHeaderRequestDTO.getExpectedDeliveryDate() != null
                ? purchaseOrderHeaderRequestDTO.getExpectedDeliveryDate()
                : existingPO.getExpectedDeliveryDate();
        validateEffectiveDates(effectiveOrderDate, effectiveDeliveryDate);
        final Vendor vendor = vendorRepo.findById(purchaseOrderHeaderRequestDTO.getVendorId()).
                orElseThrow(() -> new EntityNotFoundException("Vendor not found."));
        final Warehouse warehouse = warehouseRepo.findById(purchaseOrderHeaderRequestDTO.getWarehouseId())
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found."));
        existingPO.setVendor(vendor);
        existingPO.setWarehouse(warehouse);
        existingPO.setOrderDate(effectiveOrderDate);
        existingPO.setExpectedDeliveryDate(effectiveDeliveryDate);
        existingPO.setRemarks(purchaseOrderHeaderRequestDTO.getRemarks());
    }

    @Override
    @Transactional
    public void approvePurchaseOrder(final Long id) {
        final PurchaseOrderHeader existingPO = findPoHeaderById(id);
        if (existingPO.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only purchase orders in DRAFT status can be approved.");
        }
        if (existingPO.getPurchaseOrderLines() == null || existingPO.getPurchaseOrderLines().isEmpty()) {
            throw new IllegalStateException("Cannot approve a purchase order without line items.");
        }
        existingPO.setStatus(PurchaseOrderStatus.APPROVED);
    }

    @Override
    @Transactional
    public void cancelPurchaseOrder(final Long id) {
        final PurchaseOrderHeader existingPO = findPoHeaderById(id);
        if (existingPO.getStatus() == PurchaseOrderStatus.RECEIVED ||
                existingPO.getStatus() == PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalStateException("Cannot cancel a purchase order that has already been partially or fully received.");
        }
        if (existingPO.getStatus() == PurchaseOrderStatus.CANCELLED) {
            throw new IllegalStateException("Purchase order is already cancelled.");
        }
        existingPO.setStatus(PurchaseOrderStatus.CANCELLED);
    }

    @Override
    public void deletePurchaseOrderHeader(final Long id) {
        final PurchaseOrderHeader existingPO = findPoHeaderById(id);
        if (existingPO.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Only purchase orders in DRAFT status can be deleted.");
        }
        purchaseOrderHeaderRepo.delete(existingPO);
    }

    @Override
    public void updatePurchaseOrderReceivingStatus(final Long purchaseOrderId) {
        final PurchaseOrderHeader pHeader = findPoHeaderById(purchaseOrderId);
        if (pHeader.getPurchaseOrderLines() == null || pHeader.getPurchaseOrderLines().isEmpty()) {
            return;
        }
        boolean hasReceivedQuantity = false;
        boolean fullyReceived = true;
        for (final PurchaseOrderLine poLine : pHeader.getPurchaseOrderLines()) {
            final int ordered = poLine.getQuantityOrdered();
            final int received = poLine.getQuantityReceived() == null
                    ? 0 : poLine.getQuantityReceived();
            if (received > ordered) {
                throw new IllegalStateException("Received quantity cannot exceed ordered quantity.");
            }
            if (received > 0) {
                hasReceivedQuantity = true;
            }
            if (received < ordered) {
                fullyReceived = false;
            }
        }
        if (hasReceivedQuantity && fullyReceived) {
            pHeader.setStatus(PurchaseOrderStatus.RECEIVED);
        } else if (hasReceivedQuantity) {
            pHeader.setStatus(PurchaseOrderStatus.PARTIALLY_RECEIVED);
        }
    }

    private void validateForCreate(final PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO) {
        validateForeignKeys(purchaseOrderHeaderRequestDTO);
    }

    private void validateForeignKeys(final PurchaseOrderHeaderRequestDTO purchaseOrderHeaderRequestDTO) {
        if (purchaseOrderHeaderRequestDTO.getVendorId() == null ||
                !vendorRepo.existsById(purchaseOrderHeaderRequestDTO.getVendorId())) {
            throw new IllegalArgumentException("Vendor does not exist with the provided ID.");
        }
        if (purchaseOrderHeaderRequestDTO.getWarehouseId() == null ||
                !warehouseRepo.existsById(purchaseOrderHeaderRequestDTO.getWarehouseId())) {
            throw new IllegalArgumentException("Warehouse does not exist with the provided ID.");
        }
    }

    private PurchaseOrderHeader findPoHeaderById(final Long id) {
        return purchaseOrderHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase order not found with ID: " + id));
    }

    private void validateEffectiveDates(final LocalDate orderDate, final LocalDate expectedDeliveryDate) {
        if (orderDate == null) {
            throw new IllegalArgumentException("Order date is required.");
        }
        if (expectedDeliveryDate != null && expectedDeliveryDate.isBefore(orderDate)) {
            throw new IllegalArgumentException("Expected delivery date cannot be before order date.");
        }
    }
}