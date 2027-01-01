package com.example.laboratory_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.laboratory_service.dto.SampleRequestDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.entity.SampleRequestItem;
import com.example.laboratory_service.entity.TestType;
import com.example.laboratory_service.enums.SampleStatus;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.SampleRequestRepository;
import com.example.laboratory_service.repository.TestTypeRepository;

@Service
public class SampleRequestService {

    private final SampleRequestRepository sampleRequestRepository;
    private final TestTypeRepository testTypeRepository;

    public SampleRequestService(
            SampleRequestRepository sampleRequestRepository,
            TestTypeRepository testTypeRepository) {
        this.sampleRequestRepository = sampleRequestRepository;
        this.testTypeRepository = testTypeRepository;
    }

    @Transactional
    public SampleRequest createSampleRequest(SampleRequestDTO dto) {

        SampleRequest request = new SampleRequest();

        request.setRequestCode("LAB-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        request.setPatientId(dto.getPatientId());
        request.setRequestType(dto.getRequestType());
        request.setOrderedBy(dto.getOrderedBy());
        request.setStatus(SampleStatus.REGISTERED);

        for (var itemDTO : dto.getItems()) {

            TestType testType = testTypeRepository
                    .findById(itemDTO.getTestTypeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Test type not found: " + itemDTO.getTestTypeId()));

            if (!testType.isActive()) {
                throw new ResourceNotFoundException(
                        "Test type is inactive: " + testType.getTestName());
            }

            SampleRequestItem item = new SampleRequestItem();
            item.setSampleRequest(request);
            item.setTestType(testType);

            request.getItems().add(item);
        }

        return sampleRequestRepository.save(request);
    }
}

