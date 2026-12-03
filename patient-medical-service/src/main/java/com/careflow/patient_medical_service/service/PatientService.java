package com.careflow.patient_medical_service.service;

import com.careflow.patient_medical_service.dto.request.PatientRequest;
import com.careflow.patient_medical_service.dto.response.PatientResponse;

import java.util.List;

public interface PatientService {

    PatientResponse registerPatient(PatientRequest request);

    PatientResponse getPatientById(Long patientId);

    List<PatientResponse> getAllPatients();

    PatientResponse updatePatient(Long patientId, PatientRequest request);

    List<PatientResponse> searchPatientsByName(String name);
}
