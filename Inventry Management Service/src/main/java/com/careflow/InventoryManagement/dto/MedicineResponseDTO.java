package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class MedicineResponseDTO {
    private long medicine_id;
    private String medicine_name;
    private long category_id;
    private String category_name;
    private BigDecimal unit_price;
    private int reorder_level;
}