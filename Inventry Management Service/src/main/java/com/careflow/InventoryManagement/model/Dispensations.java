package com.careflow.InventoryManagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Dispansations")
public class Dispensations {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dispensed_id")
    private long dispensed_id;

    // forign key to prescription_id from medical Records
    @Column(name = "prescription_id", nullable = false)
    private long prescription_id;

    // forign key to the user_id in user management
    @Column(name = "dispensed_by", nullable = false)
    private long dispensed_by;

    public long getDispensedID() {
        return dispensed_id;
    }

    public void setDispensedID(long id) {
        this.dispensed_id = id;
    }

    public long getPrescriptionID() {
        return prescription_id;
    }

    public void setPrescription(long id) {
        this.prescription_id = id;
    }

    public long getDispensedBy() {
        return dispensed_by;
    }

    public void setDispensedBy(long id) {
        this.dispensed_by = id;
    }
}
