package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.PrescriptionRequestDTO;
import com.careflow.patient_medical_service.dto.response.PrescriptionResponseDTO;
import com.careflow.patient_medical_service.service.PrescriptionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
@CrossOrigin(origins = "*")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(
            PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    public ResponseEntity<PrescriptionResponseDTO> createPrescription(
            @Valid @RequestBody PrescriptionRequestDTO dto) {

        PrescriptionResponseDTO savedPrescription =
                prescriptionService.createPrescription(dto);

        return new ResponseEntity<>(
                savedPrescription,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<PrescriptionResponseDTO>>
            getPrescriptionsByConsultationId(
                    @PathVariable Long consultationId) {

        return ResponseEntity.ok(
                prescriptionService.getPrescriptionsByConsultationId(
                        consultationId)
        );
    }
}