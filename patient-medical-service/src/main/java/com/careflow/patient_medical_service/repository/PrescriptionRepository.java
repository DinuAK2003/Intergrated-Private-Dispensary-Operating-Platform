package com.careflow.patient_medical_service.repository;

import com.careflow.patient_medical_service.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository
        extends JpaRepository<Prescription, Long> {

    List<Prescription> findByConsultationId(Long consultationId);
}