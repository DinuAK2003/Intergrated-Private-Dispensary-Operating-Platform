package com.example.patient_medical_service.mapper;

import com.example.patient_medical_service.dto.request.PatientRequestDTO;
import com.example.patient_medical_service.dto.response.PatientResponseDTO;
import com.example.patient_medical_service.entity.Patient;

public class PatientMapper {

    public static Patient toEntity(PatientRequestDTO dto) {

        Patient patient = new Patient();

        patient.setFullName(dto.getFullName());
        patient.setGender(dto.getGender());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setEmail(dto.getEmail());
        patient.setAddress(dto.getAddress());

        return patient;
    }

    public static PatientResponseDTO toResponseDTO(Patient patient) {

        return new PatientResponseDTO(
                patient.getId(),
                patient.getFullName(),
                patient.getGender(),
                patient.getDateOfBirth(),
                patient.getPhoneNumber(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}