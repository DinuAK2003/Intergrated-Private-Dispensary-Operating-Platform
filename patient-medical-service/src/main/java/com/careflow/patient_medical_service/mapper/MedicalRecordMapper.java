package com.careflow.patient_medical_service.mapper;

import com.careflow.patient_medical_service.dto.request.MedicalRecordRequestDTO;
import com.careflow.patient_medical_service.dto.response.MedicalRecordResponseDTO;
import com.careflow.patient_medical_service.entity.MedicalRecord;
import com.careflow.patient_medical_service.entity.Patient;

public class MedicalRecordMapper {

    public static MedicalRecord toEntity(
            MedicalRecordRequestDTO dto,
            Patient patient) {

        MedicalRecord record = new MedicalRecord();

        record.setPatient(patient);
        record.setMedicalHistory(dto.getMedicalHistory());
        record.setAllergies(dto.getAllergies());
        record.setRecordDate(dto.getRecordDate());

        return record;
    }

    public static MedicalRecordResponseDTO toResponseDTO(
            MedicalRecord record) {

        return new MedicalRecordResponseDTO(
                record.getId(),
                record.getPatient().getId(),
                record.getMedicalHistory(),
                record.getAllergies(),
                record.getRecordDate(),
                record.getCreatedAt()
        );
    }
}