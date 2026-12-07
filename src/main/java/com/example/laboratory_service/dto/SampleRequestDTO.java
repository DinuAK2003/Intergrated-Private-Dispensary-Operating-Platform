package com.example.laboratory_service.dto;

import java.util.List;

import com.example.laboratory_service.enums.SampleRequestType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class SampleRequestDTO {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Request type is required")
    private SampleRequestType requestType;

    private Long orderedBy;

    @NotEmpty(message = "At least one test is required")
    @Valid
    private List<SampleRequestItemDTO> items;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public SampleRequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(SampleRequestType requestType) {
        this.requestType = requestType;
    }

    public Long getOrderedBy() {
        return orderedBy;
    }

    public void setOrderedBy(Long orderedBy) {
        this.orderedBy = orderedBy;
    }

    public List<SampleRequestItemDTO> getItems() {
        return items;
    }

    public void setItems(List<SampleRequestItemDTO> items) {
        this.items = items;
    }
}
