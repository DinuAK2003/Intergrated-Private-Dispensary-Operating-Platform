package com.careflow.patient_medical_service.repository;

import com.careflow.patient_medical_service.entity.InHouseTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InHouseTestRepository
        extends JpaRepository<InHouseTest, Long> {

    List<InHouseTest> findByConsultationId(Long consultationId);
}