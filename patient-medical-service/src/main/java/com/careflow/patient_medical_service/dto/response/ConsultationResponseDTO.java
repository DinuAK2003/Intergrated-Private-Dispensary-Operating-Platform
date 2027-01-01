package com.careflow.patient_medical_service.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ConsultationResponseDTO {

    private Long id;
    private Long patientId;
    private Long doctorId;
    private String symptoms;
    private String diagnosis;
    private String notes;
    private LocalDate consultationDate;
    private LocalDateTime createdAt;

    public ConsultationResponseDTO() {
    }

    public ConsultationResponseDTO(
            Long id,
            Long patientId,
            Long doctorId,
            String symptoms,
            String diagnosis,
            String notes,
            LocalDate consultationDate,
            LocalDateTime createdAt) {

        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.notes = notes;
        this.consultationDate = consultationDate;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getConsultationDate() {
        return consultationDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}