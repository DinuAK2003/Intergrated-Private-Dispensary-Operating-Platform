package com.careflow.patient_medical_service.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class InHouseTestResponseDTO {

    private Long id;
    private Long consultationId;
    private String testType;
    private String result;
    private LocalDate testDate;
    private LocalDateTime createdAt;

    public InHouseTestResponseDTO() {
    }

    public InHouseTestResponseDTO(
            Long id,
            Long consultationId,
            String testType,
            String result,
            LocalDate testDate,
            LocalDateTime createdAt) {

        this.id = id;
        this.consultationId = consultationId;
        this.testType = testType;
        this.result = result;
        this.testDate = testDate;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public String getTestType() {
        return testType;
    }

    public String getResult() {
        return result;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}