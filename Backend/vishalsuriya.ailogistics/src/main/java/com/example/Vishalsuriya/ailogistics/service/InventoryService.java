package com.example.Vishalsuriya.ailogistics.service;

import com.example.Vishalsuriya.ailogistics.dto.inventory.InventoryResponseDTO;
import com.example.Vishalsuriya.ailogistics.model.Inventory;
import com.example.Vishalsuriya.ailogistics.model.Product;
import com.example.Vishalsuriya.ailogistics.model.Warehouse;

import java.util.List;

public interface InventoryService {

    List<InventoryResponseDTO> getAllInventories();

    InventoryResponseDTO getInventoryById(Long inventoryId);

    InventoryResponseDTO getInventoryByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );

    List<InventoryResponseDTO> getByProductId(Long productId);

    List<InventoryResponseDTO> getByWarehouseId(Long warehouseId);

    boolean existsByProductAndWarehouse(
            Product product,
            Warehouse warehouse
    );

    boolean existsByProductIdAndWarehouseId(
            Long productId,
            Long warehouseId
    );

    void addInventory(Inventory inventory);

    void updateInventory(Long inventoryId, Inventory inventory);

    void deleteInventory(Long inventoryId);

    List<InventoryResponseDTO> getLowStockInventories(Integer threshold);

    void receiveStock(Long productId, Long warehouseId, Integer receivedQuantity, Integer damagedQuantity);
}
