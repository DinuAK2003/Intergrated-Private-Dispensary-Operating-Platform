package com.careflow.patient_medical_service.service.impl;

import com.careflow.patient_medical_service.dto.request.PatientRequest;
import com.careflow.patient_medical_service.dto.response.PatientResponse;
import com.careflow.patient_medical_service.entity.Patient;
import com.careflow.patient_medical_service.exception.PatientNotFoundException;
import com.careflow.patient_medical_service.repository.PatientRepository;
import com.careflow.patient_medical_service.service.PatientService;
import com.careflow.patient_medical_service.util.PatientMapper;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public PatientResponse registerPatient(PatientRequest request) {

        if (request.nic() != null
                && !request.nic().isBlank()
                && patientRepository.existsByNic(request.nic())) {

            throw new IllegalArgumentException(
                    "A patient with this NIC already exists."
            );
        }

        Patient patient = PatientMapper.toEntity(request);

        Patient savedPatient = patientRepository.save(patient);

        return PatientMapper.toResponse(savedPatient);
    }

    @Override
    public PatientResponse getPatientById(Long patientId) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + patientId
                ));

        return PatientMapper.toResponse(patient);
    }

    @Override
    public List<PatientResponse> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(PatientMapper::toResponse)
                .toList();
    }

    @Override
    public PatientResponse updatePatient(
            Long patientId,
            PatientRequest request
    ) {

        Patient existingPatient = patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + patientId
                ));

        if (request.nic() != null
                && !request.nic().isBlank()
                && !request.nic().equals(existingPatient.getNic())
                && patientRepository.existsByNic(request.nic())) {

            throw new IllegalArgumentException(
                    "Another patient with this NIC already exists."
            );
        }

        PatientMapper.updateEntity(existingPatient, request);

        Patient updatedPatient = patientRepository.save(existingPatient);

        return PatientMapper.toResponse(updatedPatient);
    }

    @Override
    public List<PatientResponse> searchPatientsByName(String name) {

        return patientRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        name,
                        name
                )
                .stream()
                .map(PatientMapper::toResponse)
                .toList();
    }
}
