package com.careflow.patient_medical_service.mapper;

import com.careflow.patient_medical_service.dto.request.ConsultationRequestDTO;
import com.careflow.patient_medical_service.dto.response.ConsultationResponseDTO;
import com.careflow.patient_medical_service.entity.Consultation;
import com.careflow.patient_medical_service.entity.Patient;

public class ConsultationMapper {

    public static Consultation toEntity(
            ConsultationRequestDTO dto,
            Patient patient) {

        Consultation consultation = new Consultation();

        consultation.setPatient(patient);
        consultation.setDoctorId(dto.getDoctorId());
        consultation.setSymptoms(dto.getSymptoms());
        consultation.setDiagnosis(dto.getDiagnosis());
        consultation.setNotes(dto.getNotes());
        consultation.setConsultationDate(dto.getConsultationDate());

        return consultation;
    }

    public static ConsultationResponseDTO toResponseDTO(
            Consultation consultation) {

        return new ConsultationResponseDTO(
                consultation.getId(),
                consultation.getPatient().getId(),
                consultation.getDoctorId(),
                consultation.getSymptoms(),
                consultation.getDiagnosis(),
                consultation.getNotes(),
                consultation.getConsultationDate(),
                consultation.getCreatedAt()
        );
    }
}