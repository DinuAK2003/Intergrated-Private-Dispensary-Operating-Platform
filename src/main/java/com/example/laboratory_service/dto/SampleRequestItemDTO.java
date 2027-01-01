package com.example.laboratory_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SampleRequestItemDTO {

    @NotNull(message = "Test type ID is required")
    @Positive(message = "Test type ID must be greater than zero")
    private Long testTypeId;

    public Long getTestTypeId() {
        return testTypeId;
    }

    public void setTestTypeId(Long testTypeId) {
        this.testTypeId = testTypeId;
    }
}