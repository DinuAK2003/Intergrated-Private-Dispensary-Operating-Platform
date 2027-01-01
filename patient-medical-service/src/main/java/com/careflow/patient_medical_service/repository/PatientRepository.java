package com.careflow.patient_medical_service.repository;

import com.careflow.patient_medical_service.entity.Patient;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByNic(String nic);

    boolean existsByNic(String nic);

    boolean existsByNicAndIdNot(String nic, Long id);

    List<Patient> findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(
            String fullName,
            String phoneNumber
    );

    List<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName,
            String lastName
    );

    List<Patient> findByPhoneNumber(String phoneNumber);

    Optional<Patient> findByEmailIgnoreCase(String email);
}