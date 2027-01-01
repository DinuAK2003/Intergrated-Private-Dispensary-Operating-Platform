package com.careflow.patient_medical_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class PrescriptionRequestDTO {

    @NotNull(message = "Consultation ID is required")
    private Long consultationId;

    @NotNull(message = "Prescribed date is required")
    private LocalDate prescribedDate;

    @NotEmpty(message = "At least one medicine is required")
    @Valid
    private List<PrescriptionItemRequestDTO> items;

    public PrescriptionRequestDTO() {
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public LocalDate getPrescribedDate() {
        return prescribedDate;
    }

    public void setPrescribedDate(LocalDate prescribedDate) {
        this.prescribedDate = prescribedDate;
    }

    public List<PrescriptionItemRequestDTO> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItemRequestDTO> items) {
        this.items = items;
    }
}