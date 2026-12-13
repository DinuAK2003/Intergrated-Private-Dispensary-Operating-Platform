package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class MedicineRequestDTO {
    private long category_id;
    private BigDecimal unit_price;
    private int reorder_level;
    private String medicine_name;
}
