package com.careflow.patient_medical_service.mapper;

import com.careflow.patient_medical_service.dto.request.InHouseTestRequestDTO;
import com.careflow.patient_medical_service.dto.response.InHouseTestResponseDTO;
import com.careflow.patient_medical_service.entity.Consultation;
import com.careflow.patient_medical_service.entity.InHouseTest;

public class InHouseTestMapper {

    public static InHouseTest toEntity(
            InHouseTestRequestDTO dto,
            Consultation consultation) {

        InHouseTest test = new InHouseTest();

        test.setConsultation(consultation);
        test.setTestType(dto.getTestType());
        test.setResult(dto.getResult());
        test.setTestDate(dto.getTestDate());

        return test;
    }

    public static InHouseTestResponseDTO toResponseDTO(
            InHouseTest test) {

        return new InHouseTestResponseDTO(
                test.getId(),
                test.getConsultation().getId(),
                test.getTestType(),
                test.getResult(),
                test.getTestDate(),
                test.getCreatedAt()
        );
    }
}