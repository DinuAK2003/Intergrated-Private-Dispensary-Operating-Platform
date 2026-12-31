package com.careflow.InventoryManagement.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Dispensation_Items")
public class DispensationItems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private long item_id;

    @ManyToOne
    @JoinColumn(name = "dispensed_id", nullable = false)
    private Dispensations dispenstions;

    @ManyToOne
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(name = "unit_price")
    private BigDecimal unit_price;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "total")
    private BigDecimal total;

    public long getItemID() {
        return item_id;
    }

    public void setItemID(long id) {
        this.item_id = id;
    }

    // to retrive the dispansation id
    public Dispensations getDispensations() {
        return dispenstions;
    }

    // set dispansation id
    public void setDispansations(Dispensations dispantation) {
        this.dispenstions = dispantation;
    }

    // retrive medicine id
    public Medicine getMedicine() {
        return medicine;
    }

    // set medicine id
    public void setMedicine(Medicine medicine_) {
        this.medicine = medicine_;
    }

    public BigDecimal getUnitPrice() {
        return unit_price;
    }

    public void setUnitPrice(BigDecimal price) {
        this.unit_price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
