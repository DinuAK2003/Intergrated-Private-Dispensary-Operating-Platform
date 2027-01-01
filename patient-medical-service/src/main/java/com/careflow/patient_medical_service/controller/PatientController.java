package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.PatientRequestDTO;
import com.careflow.patient_medical_service.dto.response.PatientResponseDTO;
import com.careflow.patient_medical_service.service.PatientService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // Register a new patient
    @PostMapping
    public ResponseEntity<PatientResponseDTO> createPatient(
            @Valid @RequestBody PatientRequestDTO patientDTO) {

        PatientResponseDTO createdPatient =
                patientService.createPatient(patientDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPatient);
    }

    // Get all patients
    @GetMapping
    public ResponseEntity<List<PatientResponseDTO>> getAllPatients() {

        return ResponseEntity.ok(
                patientService.getAllPatients()
        );
    }

    // Get patient by ID
    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> getPatientById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                patientService.getPatientById(id)
        );
    }

    // Search patients
    @GetMapping("/search")
    public ResponseEntity<List<PatientResponseDTO>> searchPatients(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                patientService.searchPatients(keyword)
        );
    }

    // Update patient
    @PutMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody PatientRequestDTO patientDTO) {

        return ResponseEntity.ok(
                patientService.updatePatient(id, patientDTO)
        );
    }

    // Delete patient
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(
            @PathVariable Long id) {

        patientService.deletePatient(id);

        return ResponseEntity.noContent().build();
    }
}