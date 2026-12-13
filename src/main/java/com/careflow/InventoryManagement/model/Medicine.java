package com.careflow.InventoryManagement.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Medicine")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicine_id")
    private long medicine_id;

    @Column(name = "medicine_name")
    private String medicine_name;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private MedicineCategory category;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unit_price;

    // the level which informs to restock the medicine
    @Column(name = "reorder_level", nullable = false)
    private int reorder_level;

    public long getMedicineID() {
        return medicine_id;
    }

    public void setMedicineID(long id) {
        this.medicine_id = id;
    }

    public String getMedicineName() {
        return medicine_name;
    }

    public void setMedicineName(String name) {
        this.medicine_name = name;
    }

    public BigDecimal getUnitPrice() {
        return unit_price;
    }

    public void setUnitPrice(BigDecimal price) {
        this.unit_price = price;
    }

    public int getReoderLevel() {
        return reorder_level;
    }

    public void setReOrderLevel(int level) {
        this.reorder_level = level;
    }

    public MedicineCategory getMedicineCategory() {
        return category;
    }

    public void setMedicineCategory(MedicineCategory category) {
        this.category = category;
    }
}
