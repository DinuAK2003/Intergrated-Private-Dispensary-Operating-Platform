package com.example.patient_medical_service.service;

import com.example.patient_medical_service.dto.request.PrescriptionRequestDTO;
import com.example.patient_medical_service.dto.response.PrescriptionResponseDTO;
import com.example.patient_medical_service.entity.Consultation;
import com.example.patient_medical_service.entity.Prescription;
import com.example.patient_medical_service.entity.PrescriptionItem;
import com.example.patient_medical_service.exception.ResourceNotFoundException;
import com.example.patient_medical_service.mapper.PrescriptionMapper;
import com.example.patient_medical_service.repository.ConsultationRepository;
import com.example.patient_medical_service.repository.PrescriptionItemRepository;
import com.example.patient_medical_service.repository.PrescriptionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final ConsultationRepository consultationRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            PrescriptionItemRepository prescriptionItemRepository,
            ConsultationRepository consultationRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.prescriptionItemRepository = prescriptionItemRepository;
        this.consultationRepository = consultationRepository;
    }

    @Transactional
    public PrescriptionResponseDTO createPrescription(
            PrescriptionRequestDTO dto) {

        Consultation consultation = consultationRepository
                .findById(dto.getConsultationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Consultation not found with ID: "
                                + dto.getConsultationId()));

        Prescription prescription = PrescriptionMapper.toEntity(
                dto.getConsultationId(),
                dto.getPrescribedDate(),
                consultation
        );

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        List<PrescriptionItem> items = dto.getItems()
                .stream()
                .map(itemDTO -> PrescriptionMapper.toItemEntity(
                        itemDTO,
                        savedPrescription))
                .toList();

        List<PrescriptionItem> savedItems =
                prescriptionItemRepository.saveAll(items);

        return PrescriptionMapper.toResponseDTO(
                savedPrescription,
                savedItems
        );
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponseDTO> getPrescriptionsByConsultationId(
            Long consultationId) {

        if (!consultationRepository.existsById(consultationId)) {
            throw new ResourceNotFoundException(
                    "Consultation not found with ID: " + consultationId);
        }

        return prescriptionRepository
                .findByConsultationId(consultationId)
                .stream()
                .map(prescription -> {
                    List<PrescriptionItem> items =
                            prescriptionItemRepository
                                    .findByPrescriptionId(prescription.getId());

                    return PrescriptionMapper.toResponseDTO(
                            prescription,
                            items
                    );
                })
                .toList();
    }
}