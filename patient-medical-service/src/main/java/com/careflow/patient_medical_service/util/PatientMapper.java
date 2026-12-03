package com.careflow.patient_medical_service.util;

import com.careflow.patient_medical_service.dto.request.PatientRequest;
import com.careflow.patient_medical_service.dto.response.PatientResponse;
import com.careflow.patient_medical_service.entity.Patient;

public final class PatientMapper {

    private PatientMapper() {
        // Prevent object creation
    }

    public static Patient toEntity(PatientRequest request) {

        Patient patient = new Patient();

        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setNic(request.nic());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhoneNumber(request.phoneNumber());
        patient.setEmail(request.email());
        patient.setAddress(request.address());
        patient.setEmergencyContactName(request.emergencyContactName());
        patient.setEmergencyContactNumber(request.emergencyContactNumber());

        return patient;
    }

    public static PatientResponse toResponse(Patient patient) {

        return new PatientResponse(
                patient.getPatientId(),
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

    public static void updateEntity(
            Patient patient,
            PatientRequest request
    ) {

        patient.setFirstName(request.firstName());
        patient.setLastName(request.lastName());
        patient.setNic(request.nic());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhoneNumber(request.phoneNumber());
        patient.setEmail(request.email());
        patient.setAddress(request.address());
        patient.setEmergencyContactName(request.emergencyContactName());
        patient.setEmergencyContactNumber(request.emergencyContactNumber());
    }
}
