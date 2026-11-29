package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.model.*;
import com.example.Vishalsuriya.ailogistics.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PurchaseReceiptHeaderServiceImpl implements PurchaseReceiptHeaderService {

    private final PurchaseReceiptHeaderRepository purchaseReceiptHeaderRepo;
    private final PurchaseOrderHeaderRepository purchaseOrderHeaderRepo;
    private final VendorRepository vendorRepo;
    private final WarehouseRepository warehouseRepo;
    private final PurchaseOrderLineRepository purchaseOrderLineRepo;
    private final PurchaseOrderHeaderService purchaseOrderHeaderService;
    private final InventoryService inventoryService;

    public PurchaseReceiptHeaderServiceImpl(
            final PurchaseReceiptHeaderRepository purchaseReceiptHeaderRepository,
            final PurchaseOrderHeaderRepository purchaseOrderHeaderRepository,
            final VendorRepository vendorRepository,
            final WarehouseRepository warehouseRepository,
            final PurchaseOrderLineRepository purchaseOrderLineRepo,
            final PurchaseOrderHeaderService purchaseOrderHeaderService,
            final InventoryService inventoryService) {

        this.purchaseReceiptHeaderRepo = purchaseReceiptHeaderRepository;
        this.purchaseOrderHeaderRepo = purchaseOrderHeaderRepository;
        this.vendorRepo = vendorRepository;
        this.warehouseRepo = warehouseRepository;
        this.purchaseOrderLineRepo = purchaseOrderLineRepo;
        this.purchaseOrderHeaderService = purchaseOrderHeaderService;
        this.inventoryService = inventoryService;
    }

    @Override
    public List<PurchaseReceiptHeader> getAllPurchaseReceiptHeaders() {
        return purchaseReceiptHeaderRepo.findAll();
    }

    @Override
    public PurchaseReceiptHeader getPurchaseReceiptHeaderById(final Long id) {
        return purchaseReceiptHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase receipt header not found with ID: " + id));
    }

    @Override
    public PurchaseReceiptHeader getPurchaseReceiptHeaderByTrxNumber(final String trxNumber) {
        return purchaseReceiptHeaderRepo.findByTrxNumber(trxNumber)
                .orElseThrow(() -> new EntityNotFoundException("Purchase receipt header not found with trxNumber: " + trxNumber));
    }

    @Override
    public List<PurchaseReceiptHeader> getPurchaseReceiptHeadersByPurchaseOrderHeaderId(final Long purchaseOrderHeaderId) {
        return purchaseReceiptHeaderRepo.findByPurchaseOrderHeaderId(purchaseOrderHeaderId);
    }

    @Override
    public List<PurchaseReceiptHeader> getPurchaseReceiptHeadersByVendorId(final Long vendorId) {
        return purchaseReceiptHeaderRepo.findByVendorId(vendorId);
    }

    @Override
    public List<PurchaseReceiptHeader> getPurchaseReceiptHeadersByWarehouseId(final Long warehouseId) {
        return purchaseReceiptHeaderRepo.findByWarehouseId(warehouseId);
    }

    @Override
    public List<PurchaseReceiptHeader> getPurchaseReceiptHeadersByStatus(final PurchaseReceiptStatus status) {
        return purchaseReceiptHeaderRepo.findByStatus(status);
    }

    @Override
    public List<PurchaseReceiptHeader> getPurchaseReceiptHeadersByReceivedBy(final String receivedBy) {
        return purchaseReceiptHeaderRepo.findByReceivedBy(receivedBy);
    }

    @Override
    public boolean existsByTrxNumber(final String trxNumber) {
        return purchaseReceiptHeaderRepo.existsByTrxNumber(trxNumber);
    }

    @Override
    @Transactional
    public void addPurchaseReceiptHeader(final PurchaseReceiptHeader purchaseReceiptHeader) {
        validateForCreate(purchaseReceiptHeader);
        final PurchaseOrderHeader poHeader = purchaseOrderHeaderRepo.findById(purchaseReceiptHeader.getPurchaseOrderHeader().getId())
                .orElseThrow(() -> new EntityNotFoundException("Purchase Order not found with ID: " + purchaseReceiptHeader.getPurchaseOrderHeader().getId()));

        final Vendor vendor = vendorRepo.findById(purchaseReceiptHeader.getVendor().getId())
                .orElseThrow(() -> new EntityNotFoundException("Vendor not found with ID: " + purchaseReceiptHeader.getVendor().getId()));

        final Warehouse warehouse = warehouseRepo.findById(purchaseReceiptHeader.getWarehouse().getId())
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found with ID: " + purchaseReceiptHeader.getWarehouse().getId()));

        if (poHeader.getStatus() != PurchaseOrderStatus.APPROVED &&
                poHeader.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalArgumentException("PR can be created only if the PO is in Approved or Partially Received status.");
        }
        if (poHeader.getVendor() == null || poHeader.getVendor().getId() == null) {
            throw new IllegalStateException("Purchase Order is not associated with a valid Vendor.");
        }
        if (!poHeader.getVendor().getId().equals(vendor.getId())) {
            throw new IllegalArgumentException("Selected Vendor does not match the Vendor on the Purchase Order.");
        }

        if (poHeader.getWarehouse() == null || poHeader.getWarehouse().getId() == null) {
            throw new IllegalStateException("Purchase Order is not associated with a valid Warehouse.");
        }

        if (!poHeader.getWarehouse().getId().equals(warehouse.getId())) {
            throw new IllegalArgumentException("Selected Warehouse does not match the Warehouse on the Purchase Order.");
        }
        purchaseReceiptHeader.setPurchaseOrderHeader(poHeader);
        purchaseReceiptHeader.setVendor(vendor);
        purchaseReceiptHeader.setWarehouse(warehouse);
        purchaseReceiptHeader.setTrxNumber("TEMP-" + UUID.randomUUID());
        purchaseReceiptHeader.setStatus(PurchaseReceiptStatus.DRAFT);
        final PurchaseReceiptHeader existingPRHeader = purchaseReceiptHeaderRepo.save(purchaseReceiptHeader);
        final int year = java.time.LocalDate.now().getYear();
        final String trxNumber = String.format("PR-%d-%03d", year, existingPRHeader.getId());
        existingPRHeader.setTrxNumber(trxNumber);
        purchaseReceiptHeaderRepo.save(existingPRHeader);
    }

    @Override
    @Transactional
    public void updatePurchaseReceiptHeader(final Long id, final PurchaseReceiptHeader purchaseReceiptHeader) {
        if (purchaseReceiptHeader == null) {
            throw new IllegalArgumentException("Purchase receipt header cannot be null.");
        }
        final PurchaseReceiptHeader existingHeader = purchaseReceiptHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase receipt header not found with ID: " + id));
        if (existingHeader.getStatus() != PurchaseReceiptStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT Purchase Receipt can be updated.");
        }
        if (purchaseReceiptHeader.getReceivedBy() != null && !purchaseReceiptHeader.getReceivedBy().trim().isEmpty()) {
            existingHeader.setReceivedBy(purchaseReceiptHeader.getReceivedBy());
        }
        if (purchaseReceiptHeader.getReceivedDate() != null) {
            existingHeader.setReceivedDate(purchaseReceiptHeader.getReceivedDate());
        }
        if (purchaseReceiptHeader.getRemarks() != null) {
            existingHeader.setRemarks(purchaseReceiptHeader.getRemarks());
        }
    }

    @Override
    @Transactional
    public void deletePurchaseReceiptHeader(final Long id) {
        final PurchaseReceiptHeader existingHeader = purchaseReceiptHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cannot delete: Purchase receipt not found with ID: " + id));
        if (existingHeader.getStatus() != PurchaseReceiptStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT Purchase Receipt can be deleted.");
        }

        if (existingHeader.getPurchaseReceiptLines() != null &&
                !existingHeader.getPurchaseReceiptLines().isEmpty()) {
            throw new IllegalArgumentException(
                    "Purchase Receipt cannot be deleted because it contains receipt lines.");
        }
        purchaseReceiptHeaderRepo.delete(existingHeader);
    }

    private void validateForCreate(final PurchaseReceiptHeader purchaseReceiptHeader) {
        if (purchaseReceiptHeader == null) {
            throw new IllegalArgumentException("Purchase receipt header cannot be null.");
        }
        if (purchaseReceiptHeader.getPurchaseOrderHeader() == null || purchaseReceiptHeader.getPurchaseOrderHeader().getId() == null) {
            throw new IllegalArgumentException("Purchase Order reference is required.");
        }
        if (purchaseReceiptHeader.getVendor() == null || purchaseReceiptHeader.getVendor().getId() == null) {
            throw new IllegalArgumentException("Vendor reference is required.");
        }
        if (purchaseReceiptHeader.getWarehouse() == null || purchaseReceiptHeader.getWarehouse().getId() == null) {
            throw new IllegalArgumentException("Warehouse reference is required.");
        }
        if (purchaseReceiptHeader.getReceivedBy() == null || purchaseReceiptHeader.getReceivedBy().trim().isEmpty()) {
            throw new IllegalArgumentException("ReceivedBy field is required.");
        }
    }

    @Transactional
    @Override
    public void commitPurchaseReceipt(final Long id) {
        final PurchaseReceiptHeader prHeader = purchaseReceiptHeaderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase Receipt not found with ID: " + id));
        final PurchaseOrderHeader poHeader = prHeader.getPurchaseOrderHeader();
        canCommitPurchaseReceipt(poHeader, prHeader);
        final List<PurchaseReceiptLine> prLinesList = prHeader.getPurchaseReceiptLines();
        for (final PurchaseReceiptLine prLine : prLinesList) {
            if (prLine.getPurchaseOrderLine() == null || prLine.getPurchaseOrderLine().getId() == null) {
                throw new IllegalStateException("Purchase Receipt Line ID " + prLine.getId()
                        + " is not associated with a Purchase Order Line.");
            }
            final Long poLineId = prLine.getPurchaseOrderLine().getId();
            final PurchaseOrderLine poLine = purchaseOrderLineRepo.findById(poLineId)
                    .orElseThrow(() -> new EntityNotFoundException("Purchase Order Line not found with ID: " + poLineId));
            if (poLine.getPurchaseOrderHeader() == null || poLine.getPurchaseOrderHeader().getId() == null) {
                throw new IllegalStateException("Purchase Order Line ID " + poLineId + " is not associated with a Purchase Order.");
            }
            if (!poLine.getPurchaseOrderHeader().getId().equals(prHeader.getPurchaseOrderHeader().getId())) {
                throw new IllegalArgumentException(
                        "Purchase Receipt Line ID " + prLine.getId()
                                + " references Purchase Order Line ID " + poLineId
                                + ", which does not belong to Purchase Order ID "
                                + prHeader.getPurchaseOrderHeader().getId() + ".");
            }
            if (prLine.getProduct() == null || prLine.getProduct().getId() == null) {
                throw new IllegalStateException("Purchase Receipt Line ID " + prLine.getId() + " does not have a valid Product reference.");
            }
            if (poLine.getProduct() == null
                    || poLine.getProduct().getId() == null) {
                throw new IllegalStateException(
                        "Purchase Order Line ID " + poLineId
                                + " does not have a valid Product reference.");
            }
            if (!prLine.getProduct().getId().equals(poLine.getProduct().getId())) {
                throw new IllegalArgumentException(
                        "Product mismatch for Purchase Receipt Line ID " + prLine.getId()
                                + ". The received Product does not match the Product "
                                + "specified in Purchase Order Line ID " + poLineId + ".");
            }
            final Integer newQuantityReceived = prLine.getQuantityReceived();
            final Integer damagedQuantity = prLine.getQuantityDamaged();
            if (newQuantityReceived == null || newQuantityReceived <= 0) {
                throw new IllegalArgumentException(
                        "Received quantity must be greater than zero for Purchase Receipt Line ID "
                                + prLine.getId() + ".");
            }
            final int remainingQuantity = poLine.getRemainingQuantity();
            if (newQuantityReceived > remainingQuantity) {
                throw new IllegalArgumentException(
                        "Cannot receive " + newQuantityReceived
                                + " units for Purchase Receipt Line ID " + prLine.getId()
                                + ". Purchase Order Line ID " + poLineId
                                + " has only " + remainingQuantity
                                + " units remaining to be received.");
            }
            if (damagedQuantity == null || damagedQuantity < 0) {
                throw new IllegalArgumentException(
                        "Damaged quantity cannot be negative or null for Purchase Receipt Line ID "
                                + prLine.getId() + ".");
            }

            if (damagedQuantity > newQuantityReceived) {
                throw new IllegalArgumentException(
                        "Damaged quantity cannot exceed received quantity for Purchase Receipt Line ID "
                                + prLine.getId() + ".");
            }
            final Warehouse warehouse = poLine.getPurchaseOrderHeader().getWarehouse();
            if (warehouse == null || warehouse.getId() == null) {
                throw new IllegalStateException(
                        "Purchase Order ID "
                                + poLine.getPurchaseOrderHeader().getId()
                                + " is not associated with a valid Warehouse.");
            }
            prLine.calculateAcceptedQuantity();
            poLine.receiveQuantity(newQuantityReceived);
            inventoryService.receiveStock(prLine.getProduct().getId(), warehouse.getId(), newQuantityReceived, damagedQuantity);
        }
        purchaseOrderHeaderService.updatePurchaseOrderReceivingStatus(prHeader.getPurchaseOrderHeader().getId());
        prHeader.setCommitted(true);
        prHeader.setStatus(PurchaseReceiptStatus.COMPLETED);
    }

    private void canCommitPurchaseReceipt(final PurchaseOrderHeader poHeader, final PurchaseReceiptHeader prHeader) {
        if (prHeader == null) {
            throw new IllegalArgumentException("Purchase Receipt cannot be null.");
        }
        if (poHeader == null || poHeader.getId() == null) {
            throw new IllegalStateException("Purchase Receipt is not associated with a valid Purchase Order.");
        }
        if (poHeader.getStatus() != PurchaseOrderStatus.APPROVED &&
                poHeader.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalStateException("Purchase Order must be APPROVED or PARTIALLY_RECEIVED to commit this receipt."
            );
        }
        if (Boolean.TRUE.equals(prHeader.getCommitted())) {
            throw new IllegalStateException("Purchase Receipt '" + prHeader.getTrxNumber() + "' is already committed.");
        }
        if (prHeader.getStatus() != PurchaseReceiptStatus.DRAFT) {
            throw new IllegalStateException(
                    "Purchase Receipt '" + prHeader.getTrxNumber()
                            + "' cannot be committed because its status is "
                            + prHeader.getStatus() + ". Only DRAFT Purchase Receipts can be committed.");
        }
        if (prHeader.getPurchaseReceiptLines() == null || prHeader.getPurchaseReceiptLines().isEmpty()) {
            throw new IllegalStateException("Purchase Receipt '" + prHeader.getTrxNumber()
                    + "' cannot be committed because it contains no receipt lines.");
        }
    }
}