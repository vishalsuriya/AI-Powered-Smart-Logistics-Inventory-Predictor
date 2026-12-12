
package com.example.Vishalsuriya.ailogistics.dto.purchaseOrderLine;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderLineRequestDTO {

    @NotNull(message = "Purchase Order Header ID is required.")
    private Long purchaseOrderHeaderId;

    @NotNull(message = "Product ID is required.")
    private Long productId;

    @NotNull(message = "Ordered quantity is required.")
    @Positive(message = "Ordered quantity must be greater than zero.")
    private Integer quantityOrdered;

    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than zero.")
    private BigDecimal unitPrice;
}
