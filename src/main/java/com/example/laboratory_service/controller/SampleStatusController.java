package com.example.laboratory_service.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.laboratory_service.dto.SampleStatusUpdateDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.service.SampleStatusService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sample-requests")
@CrossOrigin(origins = "*")
public class SampleStatusController {

    private final SampleStatusService sampleStatusService;

    public SampleStatusController(
            SampleStatusService sampleStatusService) {
        this.sampleStatusService = sampleStatusService;
    }

    @PatchMapping("/{id}/status")
    public SampleRequest updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody SampleStatusUpdateDTO dto) {

        return sampleStatusService.updateStatus(id, dto);
    }
}
