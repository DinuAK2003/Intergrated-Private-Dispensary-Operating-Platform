package com.careflow.patient_medical_service.controller;

import com.careflow.patient_medical_service.dto.request.InHouseTestRequestDTO;
import com.careflow.patient_medical_service.dto.response.InHouseTestResponseDTO;
import com.careflow.patient_medical_service.service.InHouseTestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/in-house-tests")
@CrossOrigin(origins = "*")
public class InHouseTestController {

    private final InHouseTestService inHouseTestService;

    public InHouseTestController(
            InHouseTestService inHouseTestService) {
        this.inHouseTestService = inHouseTestService;
    }

    @PostMapping
    public ResponseEntity<InHouseTestResponseDTO> createInHouseTest(
            @Valid @RequestBody InHouseTestRequestDTO dto) {

        InHouseTestResponseDTO savedTest =
                inHouseTestService.createInHouseTest(dto);

        return new ResponseEntity<>(
                savedTest,
                HttpStatus.CREATED
        );
    }

    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<InHouseTestResponseDTO>>
            getTestsByConsultationId(
                    @PathVariable Long consultationId) {

        return ResponseEntity.ok(
                inHouseTestService.getTestsByConsultationId(
                        consultationId)
        );
    }
}