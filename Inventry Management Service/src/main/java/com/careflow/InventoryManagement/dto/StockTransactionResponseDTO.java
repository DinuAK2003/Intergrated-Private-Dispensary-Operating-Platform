package com.careflow.InventoryManagement.dto;

import com.careflow.InventoryManagement.model.StockTransactionTypes;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockTransactionResponseDTO {

    private long transaction_id;
    private long medicine_id;
    private String medicine_name;
    private StockTransactionTypes type;
    private int quantity;
}
