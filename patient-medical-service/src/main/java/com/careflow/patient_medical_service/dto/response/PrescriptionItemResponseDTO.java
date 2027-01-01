package com.careflow.patient_medical_service.dto.response;

public class PrescriptionItemResponseDTO {

    private Long id;
    private Long medicineId;
    private String dosage;
    private String frequency;
    private String duration;
    private Integer quantity;

    public PrescriptionItemResponseDTO() {
    }

    public PrescriptionItemResponseDTO(
            Long id,
            Long medicineId,
            String dosage,
            String frequency,
            String duration,
            Integer quantity) {

        this.id = id;
        this.medicineId = medicineId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDuration() {
        return duration;
    }

    public Integer getQuantity() {
        return quantity;
    }
}