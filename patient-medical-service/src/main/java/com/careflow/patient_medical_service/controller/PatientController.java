package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.PatientRequest;
import com.careflow.patient_medical_service.dto.response.PatientResponse;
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
    public ResponseEntity<PatientResponse> registerPatient(
            @Valid @RequestBody PatientRequest request
    ) {

        PatientResponse response = patientService.registerPatient(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all patients
    @GetMapping
    public ResponseEntity<List<PatientResponse>> getAllPatients() {

        return ResponseEntity.ok(
                patientService.getAllPatients()
        );
    }

    // Get patient by ID
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponse> getPatientById(
            @PathVariable Long patientId
    ) {

        return ResponseEntity.ok(
                patientService.getPatientById(patientId)
        );
    }

    // Search patients by name
    @GetMapping("/search")
    public ResponseEntity<List<PatientResponse>> searchPatients(
            @RequestParam String name
    ) {

        return ResponseEntity.ok(
                patientService.searchPatientsByName(name)
        );
    }

    // Update patient details
    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponse> updatePatient(
            @PathVariable Long patientId,
            @Valid @RequestBody PatientRequest request
    ) {

        return ResponseEntity.ok(
                patientService.updatePatient(patientId, request)
        );
    }
}
