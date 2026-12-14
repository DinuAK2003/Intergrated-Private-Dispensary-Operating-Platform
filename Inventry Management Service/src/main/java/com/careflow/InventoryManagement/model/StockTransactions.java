package com.careflow.InventoryManagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Stock_Transactions")

public class StockTransactions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private long transaction_id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private StockTransactionTypes types;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    public long getTransactionID() {
        return transaction_id;
    }

    public void setTransactionID(long id) {
        this.transaction_id = id;
    }

    public StockTransactionTypes getType() {
        return types;
    }

    public void SetType(StockTransactionTypes type) {
        this.types = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
