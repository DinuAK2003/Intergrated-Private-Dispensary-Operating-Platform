package com.careflow.patient_medical_service.mapper;

import com.careflow.patient_medical_service.dto.request.PrescriptionItemRequestDTO;
import com.careflow.patient_medical_service.dto.response.PrescriptionItemResponseDTO;
import com.careflow.patient_medical_service.dto.response.PrescriptionResponseDTO;
import com.careflow.patient_medical_service.entity.Consultation;
import com.careflow.patient_medical_service.entity.Prescription;
import com.careflow.patient_medical_service.entity.PrescriptionItem;

import java.time.LocalDate;
import java.util.List;

public class PrescriptionMapper {

    public static Prescription toEntity(
            LocalDate prescribedDate,
            Consultation consultation) {

        Prescription prescription = new Prescription();

        prescription.setConsultation(consultation);
        prescription.setPrescribedDate(prescribedDate);

        return prescription;
    }

    public static PrescriptionItem toItemEntity(
            PrescriptionItemRequestDTO dto,
            Prescription prescription) {

        PrescriptionItem item = new PrescriptionItem();

        item.setPrescription(prescription);
        item.setMedicineId(dto.getMedicineId());
        item.setDosage(dto.getDosage());
        item.setFrequency(dto.getFrequency());
        item.setDuration(dto.getDuration());
        item.setQuantity(dto.getQuantity());

        return item;
    }

    public static PrescriptionItemResponseDTO toItemResponseDTO(
            PrescriptionItem item) {

        return new PrescriptionItemResponseDTO(
                item.getId(),
                item.getMedicineId(),
                item.getDosage(),
                item.getFrequency(),
                item.getDuration(),
                item.getQuantity()
        );
    }

    public static PrescriptionResponseDTO toResponseDTO(
            Prescription prescription,
            List<PrescriptionItem> items) {

        List<PrescriptionItemResponseDTO> itemDTOs = items.stream()
                .map(PrescriptionMapper::toItemResponseDTO)
                .toList();

        return new PrescriptionResponseDTO(
                prescription.getId(),
                prescription.getConsultation().getId(),
                prescription.getPrescribedDate(),
                prescription.getCreatedAt(),
                itemDTOs
        );
    }
}