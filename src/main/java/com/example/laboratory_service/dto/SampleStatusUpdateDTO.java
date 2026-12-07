package com.example.laboratory_service.dto;

import com.example.laboratory_service.enums.SampleStatus;

import jakarta.validation.constraints.NotNull;

public class SampleStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private SampleStatus status;

    public SampleStatus getStatus() {
        return status;
    }

    public void setStatus(SampleStatus status) {
        this.status = status;
    }
}

