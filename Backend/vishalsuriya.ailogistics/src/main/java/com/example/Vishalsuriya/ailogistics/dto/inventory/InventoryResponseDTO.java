package com.example.Vishalsuriya.ailogistics.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryResponseDTO {

    private Long inventoryId;

    private Long productId;

    private Long warehouseId;

    private Integer quantityOnHand;

    private Integer reservedStock;

    private Integer damagedStock;

    private Integer availableStock;

    private Integer minimumThreshold;

    private Integer reorderQuantity;
}
