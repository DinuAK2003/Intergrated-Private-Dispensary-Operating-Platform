package com.careflow.patient_medical_service.service;

import com.careflow.patient_medical_service.dto.request.ConsultationRequestDTO;
import com.careflow.patient_medical_service.dto.response.ConsultationResponseDTO;
import com.careflow.patient_medical_service.entity.Consultation;
import com.careflow.patient_medical_service.entity.Patient;
import com.careflow.patient_medical_service.exception.ResourceNotFoundException;
import com.careflow.patient_medical_service.mapper.ConsultationMapper;
import com.careflow.patient_medical_service.repository.ConsultationRepository;
import com.careflow.patient_medical_service.repository.PatientRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final PatientRepository patientRepository;

    public ConsultationService(
            ConsultationRepository consultationRepository,
            PatientRepository patientRepository) {

        this.consultationRepository = consultationRepository;
        this.patientRepository = patientRepository;
    }

    public ConsultationResponseDTO createConsultation(
            ConsultationRequestDTO dto) {

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: " + dto.getPatientId()));

        Consultation consultation =
                ConsultationMapper.toEntity(dto, patient);

        Consultation savedConsultation =
                consultationRepository.save(consultation);

        return ConsultationMapper.toResponseDTO(savedConsultation);
    }

    public List<ConsultationResponseDTO> getConsultationsByPatientId(
            Long patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException(
                    "Patient not found with ID: " + patientId);
        }

        return consultationRepository.findByPatientId(patientId)
                .stream()
                .map(ConsultationMapper::toResponseDTO)
                .toList();
    }
}