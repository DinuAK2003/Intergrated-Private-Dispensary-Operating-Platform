package com.careflow.patient_medical_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        String lastName,

        @Size(max = 20)
        String nic,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Gender is required")
        @Size(max = 20)
        String gender,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20)
        String phoneNumber,

        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @Size(max = 500)
        String address,

        @Size(max = 150)
        String emergencyContactName,

        @Size(max = 20)
        String emergencyContactNumber

) {
}
