package com.example.patient_medical_service.service;

import com.example.patient_medical_service.dto.request.PatientRequestDTO;
import com.example.patient_medical_service.dto.response.PatientResponseDTO;
import com.example.patient_medical_service.entity.Patient;
import com.example.patient_medical_service.exception.ResourceNotFoundException;
import com.example.patient_medical_service.mapper.PatientMapper;
import com.example.patient_medical_service.repository.PatientRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientDTO) {

        Patient patient = PatientMapper.toEntity(patientDTO);

        Patient savedPatient = patientRepository.save(patient);

        return PatientMapper.toResponseDTO(savedPatient);
    }

    public List<PatientResponseDTO> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(PatientMapper::toResponseDTO)
                .toList();
    }

    public PatientResponseDTO getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found with ID: " + id
                        ));

        return PatientMapper.toResponseDTO(patient);
    }

    public List<PatientResponseDTO> searchPatients(String keyword) {

        return patientRepository
                .findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(
                        keyword, keyword
                )
                .stream()
                .map(PatientMapper::toResponseDTO)
                .toList();
    }

    public PatientResponseDTO updatePatient(
            Long id,
            PatientRequestDTO updatedPatientDTO) {

        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found with ID: " + id
                        ));

        existingPatient.setFullName(updatedPatientDTO.getFullName());
        existingPatient.setGender(updatedPatientDTO.getGender());
        existingPatient.setDateOfBirth(updatedPatientDTO.getDateOfBirth());
        existingPatient.setPhoneNumber(updatedPatientDTO.getPhoneNumber());
        existingPatient.setEmail(updatedPatientDTO.getEmail());
        existingPatient.setAddress(updatedPatientDTO.getAddress());

        Patient savedPatient = patientRepository.save(existingPatient);

        return PatientMapper.toResponseDTO(savedPatient);
    }

    public void deletePatient(Long id) {

        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found with ID: " + id
                        ));

        patientRepository.delete(existingPatient);
    }
}