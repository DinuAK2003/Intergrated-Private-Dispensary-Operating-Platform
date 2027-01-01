package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.ConsultationRequestDTO;
import com.careflow.patient_medical_service.dto.response.ConsultationResponseDTO;
import com.careflow.patient_medical_service.service.ConsultationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
@CrossOrigin(origins = "*")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(
            ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<ConsultationResponseDTO> createConsultation(
            @Valid @RequestBody ConsultationRequestDTO dto) {

        ConsultationResponseDTO savedConsultation =
                consultationService.createConsultation(dto);

        return new ResponseEntity<>(
                savedConsultation,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<ConsultationResponseDTO>>
            getConsultationsByPatientId(
                    @PathVariable Long patientId) {

        return ResponseEntity.ok(
                consultationService.getConsultationsByPatientId(patientId)
        );
    }
}