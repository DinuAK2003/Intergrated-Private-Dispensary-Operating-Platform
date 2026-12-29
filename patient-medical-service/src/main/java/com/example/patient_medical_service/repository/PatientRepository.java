package com.example.patient_medical_service.repository;

import com.example.patient_medical_service.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(
            String fullName,
            String phoneNumber
    );
}