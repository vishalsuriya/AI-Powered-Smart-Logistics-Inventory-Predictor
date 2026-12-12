package com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderLineResponseDTO {

    private Long id;

    private Long purchaseOrderHeaderId;

    private Long productId;

    private Integer quantityOrdered;

    private Integer quantityReceived;

    private Integer remainingQuantity;

    private BigDecimal unitPrice;

    private BigDecimal lineTotal;

}
