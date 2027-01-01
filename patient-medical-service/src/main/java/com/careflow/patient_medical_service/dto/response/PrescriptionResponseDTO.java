package com.careflow.patient_medical_service.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PrescriptionResponseDTO {

    private Long id;
    private Long consultationId;
    private LocalDate prescribedDate;
    private LocalDateTime createdAt;
    private List<PrescriptionItemResponseDTO> items;

    public PrescriptionResponseDTO() {
    }

    public PrescriptionResponseDTO(
            Long id,
            Long consultationId,
            LocalDate prescribedDate,
            LocalDateTime createdAt,
            List<PrescriptionItemResponseDTO> items) {

        this.id = id;
        this.consultationId = consultationId;
        this.prescribedDate = prescribedDate;
        this.createdAt = createdAt;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public LocalDate getPrescribedDate() {
        return prescribedDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<PrescriptionItemResponseDTO> getItems() {
        return items;
    }
}