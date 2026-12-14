package com.careflow.InventoryManagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Medicine_Categories")
public class MedicineCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private long catogary_id;

    @Column(name = "category_name", nullable = false)
    private String category_name;

    public MedicineCategory() {

    }

    public long getCategoryID() {
        return catogary_id;
    }

    public void setCategoryID(long id) {
        this.catogary_id = id;
    }

    public String getCategoryName() {
        return category_name;
    }

    public void setCategoryName(String name) {
        this.category_name = name;
    }
}