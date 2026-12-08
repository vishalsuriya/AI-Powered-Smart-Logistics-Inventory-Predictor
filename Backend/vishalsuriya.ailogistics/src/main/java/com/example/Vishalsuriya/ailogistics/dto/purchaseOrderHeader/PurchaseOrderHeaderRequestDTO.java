package com.example.Vishalsuriya.ailogistics.dto.purchaseOrderHeader;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderHeaderRequestDTO {

    private Long vendorId;

    private Long warehouseId;

    private String remarks;

    private LocalDate orderDate;

    private LocalDate expectedDeliveryDate;
}