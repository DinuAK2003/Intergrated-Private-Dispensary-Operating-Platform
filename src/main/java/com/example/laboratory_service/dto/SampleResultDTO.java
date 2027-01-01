package com.example.laboratory_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SampleResultDTO {

    @NotNull(message = "Sample request item ID is required")
    @Positive(message = "Sample request item ID must be greater than zero")
    private Long sampleRequestItemId;

    @NotBlank(message = "Result is required")
    private String result;

    private String resultUnit;

    private String referenceRange;

    private Long resultEnteredBy;

    public Long getSampleRequestItemId() {
        return sampleRequestItemId;
    }

    public void setSampleRequestItemId(Long sampleRequestItemId) {
        this.sampleRequestItemId = sampleRequestItemId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getResultUnit() {
        return resultUnit;
    }

    public void setResultUnit(String resultUnit) {
        this.resultUnit = resultUnit;
    }

    public String getReferenceRange() {
        return referenceRange;
    }

    public void setReferenceRange(String referenceRange) {
        this.referenceRange = referenceRange;
    }

    public Long getResultEnteredBy() {
        return resultEnteredBy;
    }

    public void setResultEnteredBy(Long resultEnteredBy) {
        this.resultEnteredBy = resultEnteredBy;
    }
}
