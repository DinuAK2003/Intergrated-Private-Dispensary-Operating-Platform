package com.careflow.patient_medical_service.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedicalRecordResponseDTO {

    private Long id;
    private Long patientId;
    private String medicalHistory;
    private String allergies;
    private LocalDate recordDate;
    private LocalDateTime createdAt;

    public MedicalRecordResponseDTO() {
    }

    public MedicalRecordResponseDTO(
            Long id,
            Long patientId,
            String medicalHistory,
            String allergies,
            LocalDate recordDate,
            LocalDateTime createdAt) {

        this.id = id;
        this.patientId = patientId;
        this.medicalHistory = medicalHistory;
        this.allergies = allergies;
        this.recordDate = recordDate;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public String getAllergies() {
        return allergies;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}