package com.careflow.patient_medical_service.service;

import com.careflow.patient_medical_service.dto.request.PatientRequestDTO;
import com.careflow.patient_medical_service.dto.response.PatientResponseDTO;

import java.util.List;

public interface PatientService {

    PatientResponseDTO createPatient(PatientRequestDTO patientDTO);

    List<PatientResponseDTO> getAllPatients();

    PatientResponseDTO getPatientById(Long id);

    List<PatientResponseDTO> searchPatients(String keyword);

    PatientResponseDTO updatePatient(
            Long id,
            PatientRequestDTO updatedPatientDTO
    );

    void deletePatient(Long id);
}