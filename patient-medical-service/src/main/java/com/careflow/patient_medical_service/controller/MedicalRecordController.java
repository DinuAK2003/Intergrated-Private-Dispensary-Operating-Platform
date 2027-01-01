package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.MedicalRecordRequestDTO;
import com.careflow.patient_medical_service.dto.response.MedicalRecordResponseDTO;
import com.careflow.patient_medical_service.service.MedicalRecordService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
@CrossOrigin(origins = "*")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(
            MedicalRecordService medicalRecordService) {

        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    public ResponseEntity<MedicalRecordResponseDTO> createMedicalRecord(
            @Valid @RequestBody MedicalRecordRequestDTO dto) {

        MedicalRecordResponseDTO savedRecord =
                medicalRecordService.createMedicalRecord(dto);

        return new ResponseEntity<>(
                savedRecord,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>>
            getMedicalRecordsByPatientId(
                    @PathVariable Long patientId) {

        return ResponseEntity.ok(
                medicalRecordService
                        .getMedicalRecordsByPatientId(patientId)
        );
    }
}