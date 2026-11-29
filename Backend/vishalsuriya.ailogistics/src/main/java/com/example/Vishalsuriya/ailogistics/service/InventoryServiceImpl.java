package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.inventory.InventoryResponseDTO;
import com.example.Vishalsuriya.ailogistics.model.Inventory;
import com.example.Vishalsuriya.ailogistics.model.Product;
import com.example.Vishalsuriya.ailogistics.model.Warehouse;
import com.example.Vishalsuriya.ailogistics.repository.InventoryRepository;
import com.example.Vishalsuriya.ailogistics.repository.ProductRepository;
import com.example.Vishalsuriya.ailogistics.repository.WarehouseRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepo;
    private final ProductRepository productRepo;
    private final WarehouseRepository warehouseRepo;
    private final ProductService productService;
    private final WarehouseService warehouseService;

    public InventoryServiceImpl(
            final InventoryRepository inventoryRepository,
            final ProductRepository productRepo,
            final WarehouseRepository warehouseRepo,
            final ProductService productService,
            final WarehouseService warehouseService) {

        this.inventoryRepo = inventoryRepository;
        this.productRepo = productRepo;
        this.warehouseRepo = warehouseRepo;
        this.productService = productService;
        this.warehouseService = warehouseService;
    }

    private InventoryResponseDTO mapToResponseDTO(final Inventory inventory) {
        return new InventoryResponseDTO(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getWarehouse().getId(),
                inventory.getQuantityOnHand(),
                inventory.getReservedStock(),
                inventory.getDamagedStock(),
                inventory.getAvailableStock(),
                inventory.getMinimumThreshold(),
                inventory.getReorderQuantity()
        );
    }

    private List<InventoryResponseDTO> mapToResponseDTOList(final List<Inventory> inventoryList) {
        final List<InventoryResponseDTO> inventoryResponseDTOList = new ArrayList<>();
        for (final Inventory inventory : inventoryList) {
            inventoryResponseDTOList.add(mapToResponseDTO(inventory));
        }
        return inventoryResponseDTOList;
    }

    @Override
    public List<InventoryResponseDTO> getAllInventories() {
        final List<Inventory> inventoryList = inventoryRepo.findAll();
        return mapToResponseDTOList(inventoryList);
    }

    @Override
    public InventoryResponseDTO getInventoryById(final Long inventoryId) {
        final Inventory inventory = inventoryRepo.findById(inventoryId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found with ID: " + inventoryId));
        return mapToResponseDTO(inventory);
    }

    @Override
    public InventoryResponseDTO getInventoryByProductIdAndWarehouseId(final Long productId, final Long warehouseId) {
        final Inventory inventory = inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found with productID: "
                        + productId + " and warehouseID: " + warehouseId));
        return mapToResponseDTO(inventory);
    }

    @Override
    public List<InventoryResponseDTO> getByProductId(final Long productId) {
        final List<Inventory> inventoryList = inventoryRepo.findByProductId(productId);
        return mapToResponseDTOList(inventoryList);
    }

    @Override
    public List<InventoryResponseDTO> getByWarehouseId(final Long warehouseId) {
        final List<Inventory> inventoryList = inventoryRepo.findByWarehouseId(warehouseId);
        return mapToResponseDTOList(inventoryList);
    }

    @Override
    public boolean existsByProductAndWarehouse(final Product product, final Warehouse warehouse) {
        return inventoryRepo.existsByProductAndWarehouse(product, warehouse);
    }

    @Override
    public boolean existsByProductIdAndWarehouseId(final Long productId, final Long warehouseId) {
        return inventoryRepo.existsByProductIdAndWarehouseId(productId, warehouseId);
    }

    @Override
    @Transactional
    public void addInventory(final Inventory inventory) {
        if (inventory.getProduct() == null || inventory.getProduct().getId() == null) {
            throw new IllegalArgumentException("Product ID must be provided");
        }
        if (inventory.getWarehouse() == null || inventory.getWarehouse().getId() == null) {
            throw new IllegalArgumentException("Warehouse ID must be provided");
        }
        final Long productId = inventory.getProduct().getId();
        final Long warehouseId = inventory.getWarehouse().getId();
        validateForCreate(productId, warehouseId);
        validateForUpdate(inventory);
        final Product product = productRepo.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));

        final Warehouse warehouse = warehouseRepo.findById(warehouseId)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found with ID: " + warehouseId));
        inventory.setProduct(product);
        inventory.setWarehouse(warehouse);
        inventoryRepo.save(inventory);
    }

    @Override
    @Transactional
    public void updateInventory(final Long inventoryId, final Inventory inventory) {
        final Inventory existingInventory = findInventory(inventoryId);
        validateForUpdate(inventory);
        existingInventory.setQuantityOnHand(inventory.getQuantityOnHand());
        existingInventory.setDamagedStock(inventory.getDamagedStock());
        existingInventory.setMinimumThreshold(inventory.getMinimumThreshold());
        existingInventory.setReorderQuantity(inventory.getReorderQuantity());
        existingInventory.setReservedStock(inventory.getReservedStock());
    }

    @Override
    @Transactional
    public void deleteInventory(final Long inventoryId) {
        final Inventory inventory = inventoryRepo.findById(inventoryId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found with ID: " + inventoryId));
        inventoryRepo.delete(inventory);
    }

    @Override
    public List<InventoryResponseDTO> getLowStockInventories(final Integer threshold) {
        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be null or negative.");
        }
        final List<Inventory> inventoryList = inventoryRepo.findByQuantityOnHandLessThanEqual(threshold);
        return mapToResponseDTOList(inventoryList);
    }


    private void validateForCreate(final Long productId, final Long warehouseId) {
        final boolean exists = existsByProductIdAndWarehouseId(productId, warehouseId);
        if (exists) {
            throw new EntityExistsException(
                    "Inventory already exists for Product ID: " + productId + " and Warehouse ID: " + warehouseId
            );
        }
    }

    private void validateForUpdate(final Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory details are required");
        }
        if (inventory.getQuantityOnHand() == null || inventory.getQuantityOnHand() < 0) {
            throw new IllegalArgumentException("Quantity on hand cannot be null or negative");
        }
        if (inventory.getReservedStock() == null || inventory.getReservedStock() < 0) {
            throw new IllegalArgumentException("Reserved stock cannot be null or negative");
        }
        if (inventory.getDamagedStock() == null || inventory.getDamagedStock() < 0) {
            throw new IllegalArgumentException("Damaged stock cannot be null or negative");
        }
        if (inventory.getMinimumThreshold() == null || inventory.getMinimumThreshold() < 1) {
            throw new IllegalArgumentException("Minimum threshold must be at least 1");
        }
        if (inventory.getReorderQuantity() == null || inventory.getReorderQuantity() < 0) {
            throw new IllegalArgumentException("Reorder quantity cannot be null or negative");
        }
        final int unavailableStock = Math.addExact(inventory.getReservedStock(), inventory.getDamagedStock()
        );
        if (unavailableStock > inventory.getQuantityOnHand()) {
            throw new IllegalArgumentException("Reserved stock plus damaged stock cannot exceed quantity on hand"
            );
        }
    }

    private Inventory findInventory(final Long inventoryId) {
        return inventoryRepo.findById(inventoryId)
                .orElseThrow(() -> new EntityNotFoundException("Inventory not found with ID: " + inventoryId));
    }

    @Override
    @Transactional
    public void receiveStock(final Long productId, final Long warehouseId, final Integer receivedQuantity,
                             final Integer damagedQuantity) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Valid product ID is required.");
        }

        if (warehouseId == null || warehouseId <= 0) {
            throw new IllegalArgumentException("Valid warehouse ID is required.");
        }
        if (receivedQuantity == null || receivedQuantity <= 0) {
            throw new IllegalArgumentException("Received quantity should be greater than zero.");
        }
        if (damagedQuantity == null || damagedQuantity < 0) {
            throw new IllegalArgumentException("Damaged quantity cannot be negative or null.");
        }
        if (damagedQuantity > receivedQuantity) {
            throw new IllegalArgumentException("Damaged quantity cannot exceed received quantity.");
        }
        final Inventory inventory = inventoryRepo.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseGet(() -> {
                    final Inventory newInventory = new Inventory();
                    final Product product = productService.getProductEntityById(productId);
                    final Warehouse warehouse = warehouseService.getWarehouseEntityById(warehouseId);
                    newInventory.setProduct(product);
                    newInventory.setWarehouse(warehouse);
                    newInventory.setMinimumThreshold(1);
                    return newInventory;
                });
        final int updatedQuantityOnHand = Math.addExact(inventory.getQuantityOnHand(), receivedQuantity);
        final int updatedDamagedStock = Math.addExact(inventory.getDamagedStock(), damagedQuantity);
        inventory.setQuantityOnHand(updatedQuantityOnHand);
        inventory.setDamagedStock(updatedDamagedStock);
        inventoryRepo.save(inventory);
    }
}