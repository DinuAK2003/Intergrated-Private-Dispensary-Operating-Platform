package com.careflow.InventoryManagement.dto;

import com.careflow.InventoryManagement.model.StockTransactionTypes;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockTransactionRequestDTO {

    private long medicine_id;
    private StockTransactionTypes types;
    private int quantity;
}
