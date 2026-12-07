package com.example.laboratory_service.dto;

import jakarta.validation.constraints.NotNull;

public class SampleRequestItemDTO {

    @NotNull(message = "Test type ID is required")
    private Long testTypeId;

    public Long getTestTypeId() {
        return testTypeId;
    }

    public void setTestTypeId(Long testTypeId) {
        this.testTypeId = testTypeId;
    }
}

