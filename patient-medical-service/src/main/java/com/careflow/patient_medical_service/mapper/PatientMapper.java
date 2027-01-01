package com.careflow.patient_medical_service.mapper;

import com.careflow.patient_medical_service.dto.request.PatientRequestDTO;
import com.careflow.patient_medical_service.dto.response.PatientResponseDTO;
import com.careflow.patient_medical_service.entity.Patient;

public final class PatientMapper {

    private PatientMapper() {
        // Prevent object creation.
    }

    public static Patient toEntity(PatientRequestDTO dto) {

        Patient patient = new Patient();

        updateEntity(patient, dto);

        return patient;
    }

    public static void updateEntity(
            Patient patient,
            PatientRequestDTO dto
    ) {

        String firstName = dto.getFirstName();
        String lastName = dto.getLastName();
        String fullName = dto.getFullName();

        if (fullName == null || fullName.isBlank()) {
            fullName = ((firstName == null ? "" : firstName.trim()) + " "
                    + (lastName == null ? "" : lastName.trim())).trim();
        }

        patient.setFullName(fullName);
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setNic(dto.getNic());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setEmail(dto.getEmail());
        patient.setAddress(dto.getAddress());
        patient.setEmergencyContactName(dto.getEmergencyContactName());
        patient.setEmergencyContactNumber(dto.getEmergencyContactNumber());
    }

    public static PatientResponseDTO toResponseDTO(Patient patient) {

        return new PatientResponseDTO(
                patient.getId(),
                patient.getFullName(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getNic(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhoneNumber(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getEmergencyContactName(),
                patient.getEmergencyContactNumber(),
                patient.getCreatedAt(),
                patient.getUpdatedAt()
        );
    }
}