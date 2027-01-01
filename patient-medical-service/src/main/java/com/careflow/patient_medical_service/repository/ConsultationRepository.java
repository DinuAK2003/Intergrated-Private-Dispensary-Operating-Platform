package com.careflow.patient_medical_service.repository;

import com.careflow.patient_medical_service.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultationRepository
        extends JpaRepository<Consultation, Long> {

    List<Consultation> findByPatientId(Long patientId);
}