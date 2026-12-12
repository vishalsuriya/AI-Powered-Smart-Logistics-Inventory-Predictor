package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineRequestDTO;
import com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine.PurchaseOrderLineResponseDTO;
import com.example.Vishalsuriya.ailogistics.model.*;
import com.example.Vishalsuriya.ailogistics.repository.ProductRepository;
import com.example.Vishalsuriya.ailogistics.repository.PurchaseOrderHeaderRepository;
import com.example.Vishalsuriya.ailogistics.repository.PurchaseOrderLineRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class PurchaseOrderLineServiceImpl implements PurchaseOrderLineService {

    private final PurchaseOrderLineRepository purchaseOrderLineRepo;
    private final PurchaseOrderHeaderRepository purchaseOrderHeaderRepo;
    private final ProductRepository productRepo;

    public PurchaseOrderLineServiceImpl(final PurchaseOrderLineRepository purchaseOrderLineRepository,
                                        final PurchaseOrderHeaderRepository purchaseOrderHeaderRepo,
                                        final ProductRepository productRepo) {
        this.purchaseOrderLineRepo = purchaseOrderLineRepository;
        this.purchaseOrderHeaderRepo = purchaseOrderHeaderRepo;
        this.productRepo = productRepo;
    }

    private PurchaseOrderLineResponseDTO mapToResponseDTO(final PurchaseOrderLine purchaseOrderLine) {
        final PurchaseOrderLineResponseDTO purchaseOrderLineResponseDTO = new PurchaseOrderLineResponseDTO();
        purchaseOrderLineResponseDTO.setId(purchaseOrderLine.getId());
        purchaseOrderLineResponseDTO.setLineTotal(purchaseOrderLine.getLineTotal());
        purchaseOrderLineResponseDTO.setProductId(purchaseOrderLine.getProduct().getId());
        purchaseOrderLineResponseDTO.setPurchaseOrderHeaderId(purchaseOrderLine.getPurchaseOrderHeader().getId());
        purchaseOrderLineResponseDTO.setQuantityOrdered(purchaseOrderLine.getQuantityOrdered());
        purchaseOrderLineResponseDTO.setQuantityReceived(purchaseOrderLine.getQuantityReceived());
        purchaseOrderLineResponseDTO.setRemainingQuantity(purchaseOrderLine.getRemainingQuantity());
        purchaseOrderLineResponseDTO.setUnitPrice(purchaseOrderLine.getUnitPrice());
        return purchaseOrderLineResponseDTO;
    }

    private List<PurchaseOrderLineResponseDTO> mapToResponseDTOList(final List<PurchaseOrderLine> purchaseOrderLineList) {
        final List<PurchaseOrderLineResponseDTO> purchaseOrderLineResponseDTOList = new ArrayList<>();
        for (final PurchaseOrderLine line : purchaseOrderLineList) {
            purchaseOrderLineResponseDTOList.add(mapToResponseDTO(line));
        }
        return purchaseOrderLineResponseDTOList;
    }

    @Override
    public List<PurchaseOrderLineResponseDTO> getAllPurchaseOrderLines() {
        final List<PurchaseOrderLine> purchaseOrderLineList = purchaseOrderLineRepo.findAll();
        return mapToResponseDTOList(purchaseOrderLineList);
    }

    @Override
    public PurchaseOrderLineResponseDTO getPurchaseOrderLineById(final Long id) {
        final PurchaseOrderLine purchaseOrderLine = purchaseOrderLineRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase line not found with ID: " + id));
        return mapToResponseDTO(purchaseOrderLine);
    }

    @Override
    public PurchaseOrderLineResponseDTO getByPurchaseOrderHeaderIdAndProductId(final Long purchaseOrderHeaderId, final Long productId) {
        final PurchaseOrderLine purchaseOrderLine = purchaseOrderLineRepo.findByPurchaseOrderHeaderIdAndProductId(purchaseOrderHeaderId, productId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Purchase line not found for Header ID: " + purchaseOrderHeaderId + " and Product ID: " + productId));
        return mapToResponseDTO(purchaseOrderLine);
    }

    @Override
    public List<PurchaseOrderLineResponseDTO> getByProductId(final Long productId) {
        final List<PurchaseOrderLine> purchaseOrderLineList = purchaseOrderLineRepo.findByProductId(productId);
        return mapToResponseDTOList(purchaseOrderLineList);
    }

    @Override
    public List<PurchaseOrderLineResponseDTO> getByPurchaseOrderHeaderId(final Long purchaseOrderHeaderId) {
        final List<PurchaseOrderLine> purchaseOrderLineList = purchaseOrderLineRepo.findByPurchaseOrderHeaderId(purchaseOrderHeaderId);
        return mapToResponseDTOList(purchaseOrderLineList);
    }

    @Override
    public void addPurchaseOrderLine(final PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO) {
        if (purchaseOrderLineRequestDTO == null) {
            throw new IllegalArgumentException("Purchase Order Line request cannot be null.");
        }
        if (purchaseOrderLineRequestDTO.getPurchaseOrderHeaderId() == null) {
            throw new IllegalArgumentException("Purchase Order Header reference is required.");
        }
        final PurchaseOrderHeader header = purchaseOrderHeaderRepo.findById(purchaseOrderLineRequestDTO.getPurchaseOrderHeaderId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Purchase Order Header not found with ID: " + purchaseOrderLineRequestDTO.getPurchaseOrderHeaderId()));
        validateDraftStatus(header, "add lines to");
        validateLineQuantitiesAndPrices(purchaseOrderLineRequestDTO.getQuantityOrdered(),
                purchaseOrderLineRequestDTO.getUnitPrice());
        final Product product = validateForCreate(purchaseOrderLineRequestDTO, header);
        final PurchaseOrderLine purchaseOrderLine = new PurchaseOrderLine();
        purchaseOrderLine.setProduct(product);
        purchaseOrderLine.setPurchaseOrderHeader(header);
        purchaseOrderLine.setQuantityOrdered(purchaseOrderLineRequestDTO.getQuantityOrdered());
        purchaseOrderLine.setUnitPrice(purchaseOrderLineRequestDTO.getUnitPrice());
        purchaseOrderLineRepo.save(purchaseOrderLine);
        recalculateTotalAndSaveHeader(header);
    }

    @Override
    @Transactional
    public void updatePurchaseOrderLine(final Long id, final PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO) {
        if (purchaseOrderLineRequestDTO == null) {
            throw new IllegalArgumentException("Purchase Order Line request cannot be null.");
        }
        final PurchaseOrderLine existingLine = purchaseOrderLineRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Purchase order line not found with ID: " + id));
        final PurchaseOrderHeader header = existingLine.getPurchaseOrderHeader();
        validateDraftStatus(header, "update lines in");
        validateLineQuantitiesAndPrices(purchaseOrderLineRequestDTO.getQuantityOrdered(), purchaseOrderLineRequestDTO.getUnitPrice());
        validateForUpdate(existingLine, purchaseOrderLineRequestDTO);
        existingLine.setQuantityOrdered(purchaseOrderLineRequestDTO.getQuantityOrdered());
        existingLine.setUnitPrice(purchaseOrderLineRequestDTO.getUnitPrice());
        recalculateTotalAndSaveHeader(header);
    }

    @Override
    public void deletePurchaseOrderLine(final Long id) {
        final PurchaseOrderLine existingLine = purchaseOrderLineRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cannot delete. Purchase order line not found with ID: " + id));

        final PurchaseOrderHeader header = existingLine.getPurchaseOrderHeader();
        validateDraftStatus(header, "delete lines from");
        purchaseOrderLineRepo.delete(existingLine);
        recalculateTotalAndSaveHeader(header);
    }

    @Override
    public boolean existsByPurchaseOrderHeaderIdAndProductId(final Long purchaseOrderHeaderId, final Long productId) {
        return purchaseOrderLineRepo.existsByPurchaseOrderHeaderIdAndProductId(purchaseOrderHeaderId, productId);
    }

    private Product validateForCreate(final PurchaseOrderLineRequestDTO requestDTO, final PurchaseOrderHeader header) {
        if (requestDTO.getProductId() == null) {
            throw new IllegalArgumentException("Product reference is required.");
        }
        final Product product = productRepo.findById(requestDTO.getProductId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Product not found with ID: " + requestDTO.getProductId()));
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Product cannot be added because its status is: " + product.getStatus());
        }
        if (purchaseOrderLineRepo.existsByPurchaseOrderHeaderIdAndProductId(header.getId(), product.getId())) {
            throw new EntityExistsException("This product is already added to this Purchase Order.");
        }
        return product;
    }

    private void validateForUpdate(final PurchaseOrderLine existingLine, final PurchaseOrderLineRequestDTO purchaseOrderLineRequestDTO) {
        final int receivedQuantity = existingLine.getQuantityReceived() == null
                ? 0 : existingLine.getQuantityReceived();
        if (purchaseOrderLineRequestDTO.getQuantityOrdered() < receivedQuantity) {
            throw new IllegalArgumentException("Ordered quantity cannot be less than already received quantity.");
        }
    }

    private void validateDraftStatus(final PurchaseOrderHeader header, final String action) {
        if (header.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException("Cannot " + action + " a Purchase Order with status: " + header.getStatus() + ". Must be in DRAFT status.");
        }
    }

    private void validateLineQuantitiesAndPrices(final Integer quantity, final BigDecimal unitPrice) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Ordered quantity must be greater than zero.");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
    }

    private void recalculateTotalAndSaveHeader(final PurchaseOrderHeader header) {
        final List<PurchaseOrderLine> purchaseOrderLines = purchaseOrderLineRepo.findByPurchaseOrderHeaderId(header.getId());
        final BigDecimal calculatedTotal = purchaseOrderLines.stream()
                .map(line -> line.getLineTotal() != null ? line.getLineTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        header.setTotalAmount(calculatedTotal);
        purchaseOrderHeaderRepo.save(header);
    }
}