package com.careflow.patient_medical_service.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientResponse(

        Long patientId,
        String firstName,
        String lastName,
        String nic,
        LocalDate dateOfBirth,
        String gender,
        String phoneNumber,
        String email,
        String address,
        String emergencyContactName,
        String emergencyContactNumber,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
