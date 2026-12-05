package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DispansationItemsResponseDTO {

    private long itemId;
    private long dispensedId;
    private long medicineId;
    private String medicineName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal total;
}