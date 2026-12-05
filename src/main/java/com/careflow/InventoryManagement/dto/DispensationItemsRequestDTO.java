package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DispensationItemsRequestDTO {

    private long dispensedId;
    private long medicineId;
    private int quantity;
}