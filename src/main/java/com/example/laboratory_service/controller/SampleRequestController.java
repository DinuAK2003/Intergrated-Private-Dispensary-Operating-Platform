package com.example.laboratory_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.laboratory_service.dto.SampleRequestDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.service.SampleRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sample-requests")
@CrossOrigin(origins = "*")
public class SampleRequestController {

    private final SampleRequestService sampleRequestService;

    public SampleRequestController(
            SampleRequestService sampleRequestService) {
        this.sampleRequestService = sampleRequestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SampleRequest createSampleRequest(
            @Valid @RequestBody SampleRequestDTO dto) {

        return sampleRequestService.createSampleRequest(dto);
    }
}

