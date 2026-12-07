package com.example.laboratory_service.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.laboratory_service.dto.SampleResultDTO;
import com.example.laboratory_service.entity.SampleRequestItem;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.SampleRequestItemRepository;

@Service
public class SampleResultService {

    private final SampleRequestItemRepository sampleRequestItemRepository;

    public SampleResultService(
            SampleRequestItemRepository sampleRequestItemRepository) {
        this.sampleRequestItemRepository = sampleRequestItemRepository;
    }

    @Transactional
    public SampleRequestItem enterResult(SampleResultDTO dto) {

        SampleRequestItem item = sampleRequestItemRepository
                .findById(dto.getSampleRequestItemId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sample request item not found"));

        item.setResult(dto.getResult());
        item.setResultUnit(dto.getResultUnit());
        item.setReferenceRange(dto.getReferenceRange());
        item.setResultEnteredBy(dto.getResultEnteredBy());
        item.setResultEnteredAt(LocalDateTime.now());
        item.setCompleted(true);

        return sampleRequestItemRepository.save(item);
    }
}

