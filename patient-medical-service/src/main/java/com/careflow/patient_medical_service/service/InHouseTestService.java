package com.careflow.patient_medical_service.service;

import com.careflow.patient_medical_service.dto.request.InHouseTestRequestDTO;
import com.careflow.patient_medical_service.dto.response.InHouseTestResponseDTO;
import com.careflow.patient_medical_service.entity.Consultation;
import com.careflow.patient_medical_service.entity.InHouseTest;
import com.careflow.patient_medical_service.exception.ResourceNotFoundException;
import com.careflow.patient_medical_service.mapper.InHouseTestMapper;
import com.careflow.patient_medical_service.repository.ConsultationRepository;
import com.careflow.patient_medical_service.repository.InHouseTestRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InHouseTestService {

    private final InHouseTestRepository inHouseTestRepository;
    private final ConsultationRepository consultationRepository;

    public InHouseTestService(
            InHouseTestRepository inHouseTestRepository,
            ConsultationRepository consultationRepository) {

        this.inHouseTestRepository = inHouseTestRepository;
        this.consultationRepository = consultationRepository;
    }

    @Transactional
    public InHouseTestResponseDTO createInHouseTest(
            InHouseTestRequestDTO dto) {

        Consultation consultation = consultationRepository
                .findById(dto.getConsultationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Consultation not found with ID: "
                                + dto.getConsultationId()));

        InHouseTest test = InHouseTestMapper.toEntity(
                dto,
                consultation
        );

        InHouseTest savedTest = inHouseTestRepository.save(test);

        return InHouseTestMapper.toResponseDTO(savedTest);
    }

    @Transactional(readOnly = true)
    public List<InHouseTestResponseDTO> getTestsByConsultationId(
            Long consultationId) {

        if (!consultationRepository.existsById(consultationId)) {
            throw new ResourceNotFoundException(
                    "Consultation not found with ID: " + consultationId);
        }

        return inHouseTestRepository
                .findByConsultationId(consultationId)
                .stream()
                .map(InHouseTestMapper::toResponseDTO)
                .toList();
    }
}