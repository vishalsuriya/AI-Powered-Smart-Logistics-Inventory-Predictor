package com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader;

import com.example.Vishalsuriya.ailogistics.model.PurchaseOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderHeaderResponseDTO {

    private Long id;

    private String trxNumber;

    private Long vendorId;

    private Long warehouseId;

    private PurchaseOrderStatus status;

    private BigDecimal totalAmount;

    private String remarks;

    private LocalDate orderDate;

    private LocalDate expectedDeliveryDate;
}