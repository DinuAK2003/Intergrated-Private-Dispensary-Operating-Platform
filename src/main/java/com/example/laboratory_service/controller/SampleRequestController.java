
package com.example.laboratory_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.laboratory_service.dto.SampleRequestDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.enums.SampleStatus;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.SampleRequestRepository;
import com.example.laboratory_service.service.SampleRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sample-requests")
@CrossOrigin(origins = "*")
public class SampleRequestController {

    private final SampleRequestService sampleRequestService;
    private final SampleRequestRepository sampleRequestRepository;

    public SampleRequestController(
            SampleRequestService sampleRequestService,
            SampleRequestRepository sampleRequestRepository) {
        this.sampleRequestService = sampleRequestService;
        this.sampleRequestRepository = sampleRequestRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SampleRequest createSampleRequest(
            @Valid @RequestBody SampleRequestDTO dto) {

        return sampleRequestService.createSampleRequest(dto);
    }

    @GetMapping
    public List<SampleRequest> getAllSampleRequests() {
        return sampleRequestRepository.findAll();
    }

    @GetMapping("/{id}")
    public SampleRequest getSampleRequestById(
            @PathVariable Long id) {

        return sampleRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sample request not found"));
    }

   
   @GetMapping("/patient/{patientId}")
    public List<SampleRequest> getSampleRequestsByPatientId(
        @PathVariable Long patientId) {

         return sampleRequestRepository.findByPatientId(patientId);
}


   @GetMapping("/status/{status}")
    public List<SampleRequest> getSampleRequestsByStatus(
        @PathVariable SampleStatus status) {

        return sampleRequestRepository.findByStatus(status);
}
}
