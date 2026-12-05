package com.example.laboratory_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.enums.SampleStatus;

public interface SampleRequestRepository
        extends JpaRepository<SampleRequest, Long> {

    Optional<SampleRequest> findByRequestCode(String requestCode);

    List<SampleRequest> findByPatientId(Long patientId);

    List<SampleRequest> findByStatus(SampleStatus status);

}

