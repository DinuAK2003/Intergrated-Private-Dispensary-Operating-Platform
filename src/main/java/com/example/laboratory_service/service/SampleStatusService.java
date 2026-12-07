package com.example.laboratory_service.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.laboratory_service.dto.SampleStatusUpdateDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.enums.SampleStatus;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.SampleRequestRepository;

@Service
public class SampleStatusService {

    private final SampleRequestRepository sampleRequestRepository;

    public SampleStatusService(
            SampleRequestRepository sampleRequestRepository) {
        this.sampleRequestRepository = sampleRequestRepository;
    }

    @Transactional
    public SampleRequest updateStatus(Long id, SampleStatusUpdateDTO dto) {

        SampleRequest request = sampleRequestRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sample request not found"));

        SampleStatus newStatus = dto.getStatus();

        request.setStatus(newStatus);

        if (newStatus == SampleStatus.COLLECTED) {
            request.setCollectedAt(LocalDateTime.now());
        }

        if (newStatus == SampleStatus.COMPLETED) {
            request.setCompletedAt(LocalDateTime.now());
        }

        return sampleRequestRepository.save(request);
    }
}

