package com.careflow.patient_medical_service.service.impl;

import com.careflow.patient_medical_service.dto.request.PatientRequestDTO;
import com.careflow.patient_medical_service.dto.response.PatientResponseDTO;
import com.careflow.patient_medical_service.entity.Patient;
import com.careflow.patient_medical_service.exception.PatientNotFoundException;
import com.careflow.patient_medical_service.mapper.PatientMapper;
import com.careflow.patient_medical_service.repository.PatientRepository;
import com.careflow.patient_medical_service.service.PatientService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public PatientResponseDTO createPatient(PatientRequestDTO patientDTO) {

        if (patientDTO.getNic() != null
                && !patientDTO.getNic().isBlank()
                && patientRepository.existsByNic(patientDTO.getNic())) {

            throw new IllegalArgumentException(
                    "A patient with this NIC already exists."
            );
        }

        if (patientDTO.getPhoneNumber() != null
                && !patientRepository.findByPhoneNumber(
                        patientDTO.getPhoneNumber()
                ).isEmpty()) {

            throw new IllegalArgumentException(
                    "A patient with this phone number already exists."
            );
        }

        Patient patient = PatientMapper.toEntity(patientDTO);

        Patient savedPatient = patientRepository.save(patient);

        return PatientMapper.toResponseDTO(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDTO> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(PatientMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDTO getPatientById(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + id
                ));

        return PatientMapper.toResponseDTO(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDTO> searchPatients(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllPatients();
        }

        String searchKeyword = keyword.trim();

        return patientRepository
                .findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(
                        searchKeyword,
                        searchKeyword
                )
                .stream()
                .map(PatientMapper::toResponseDTO)
                .toList();
    }

    @Override
    public PatientResponseDTO updatePatient(
            Long id,
            PatientRequestDTO updatedPatientDTO
    ) {

        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + id
                ));

        String nic = updatedPatientDTO.getNic();

        if (nic != null
                && !nic.isBlank()
                && patientRepository.existsByNicAndIdNot(nic, id)) {

            throw new IllegalArgumentException(
                    "Another patient with this NIC already exists."
            );
        }

        String phoneNumber = updatedPatientDTO.getPhoneNumber();

        if (phoneNumber != null) {

            boolean duplicatePhone = patientRepository
                    .findByPhoneNumber(phoneNumber)
                    .stream()
                    .anyMatch(patient -> !patient.getId().equals(id));

            if (duplicatePhone) {
                throw new IllegalArgumentException(
                        "Another patient with this phone number already exists."
                );
            }
        }

        PatientMapper.updateEntity(existingPatient, updatedPatientDTO);

        Patient updatedPatient = patientRepository.save(existingPatient);

        return PatientMapper.toResponseDTO(updatedPatient);
    }

    @Override
    public void deletePatient(Long id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + id
                ));

        patientRepository.delete(patient);
    }
}