package com.careflow.patient_medical_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class InHouseTestRequestDTO {

    @NotNull(message = "Consultation ID is required")
    private Long consultationId;

    @NotBlank(message = "Test type is required")
    @Pattern(
        regexp = "ECG|EYE_CHECK",
        message = "Test type must be ECG or EYE_CHECK"
    )
    private String testType;

    @NotBlank(message = "Test result is required")
    @Size(max = 5000)
    private String result;

    @NotNull(message = "Test date is required")
    private LocalDate testDate;

    public InHouseTestRequestDTO() {
    }

    public Long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(Long consultationId) {
        this.consultationId = consultationId;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public void setTestDate(LocalDate testDate) {
        this.testDate = testDate;
    }
}