package com.careflow.patient_medical_service.service;

import com.careflow.patient_medical_service.dto.request.MedicalRecordRequestDTO;
import com.careflow.patient_medical_service.dto.response.MedicalRecordResponseDTO;
import com.careflow.patient_medical_service.entity.MedicalRecord;
import com.careflow.patient_medical_service.entity.Patient;
import com.careflow.patient_medical_service.exception.ResourceNotFoundException;
import com.careflow.patient_medical_service.mapper.MedicalRecordMapper;
import com.careflow.patient_medical_service.repository.MedicalRecordRepository;
import com.careflow.patient_medical_service.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;

    public MedicalRecordService(
            MedicalRecordRepository medicalRecordRepository,
            PatientRepository patientRepository) {

        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
    }

    public MedicalRecordResponseDTO createMedicalRecord(
            MedicalRecordRequestDTO dto) {

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found with ID: " + dto.getPatientId()
                        ));

        MedicalRecord record = MedicalRecordMapper.toEntity(dto, patient);

        MedicalRecord savedRecord =
                medicalRecordRepository.save(record);

        return MedicalRecordMapper.toResponseDTO(savedRecord);
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByPatientId(
            Long patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException(
                    "Patient not found with ID: " + patientId
            );
        }

        return medicalRecordRepository.findByPatientId(patientId)
                .stream()
                .map(MedicalRecordMapper::toResponseDTO)
                .toList();
    }
}