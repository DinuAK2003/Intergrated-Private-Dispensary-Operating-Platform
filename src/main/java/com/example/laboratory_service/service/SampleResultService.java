
package com.example.laboratory_service.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.laboratory_service.dto.SampleResultDTO;
import com.example.laboratory_service.entity.SampleRequest;
import com.example.laboratory_service.entity.SampleRequestItem;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.SampleRequestItemRepository;
import com.example.laboratory_service.repository.SampleRequestRepository;

@Service
public class SampleResultService {

    private final SampleRequestItemRepository sampleRequestItemRepository;
    private final SampleRequestRepository sampleRequestRepository;

    public SampleResultService(
            SampleRequestItemRepository sampleRequestItemRepository,
            SampleRequestRepository sampleRequestRepository) {

        this.sampleRequestItemRepository = sampleRequestItemRepository;
        this.sampleRequestRepository = sampleRequestRepository;
    }

    @Transactional
    public SampleRequestItem enterResult(SampleResultDTO dto) {

        SampleRequestItem item = sampleRequestItemRepository
                .findById(dto.getSampleRequestItemId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sample request item not found"));

        item.setResult(dto.getResult());
        item.setResultUnit(dto.getResultUnit());
        item.setReferenceRange(dto.getReferenceRange());
        item.setResultEnteredBy(dto.getResultEnteredBy());
        item.setResultEnteredAt(LocalDateTime.now());
        item.setCompleted(true);

        SampleRequestItem savedItem =
                sampleRequestItemRepository.save(item);

        SampleRequest request = item.getSampleRequest();

        boolean allCompleted =
                !request.getItems().isEmpty()
                && request.getItems().stream()
                        .allMatch(SampleRequestItem::isCompleted);

        if (allCompleted) {
            request.setReportReady(true);
            sampleRequestRepository.save(request);
        }

        return savedItem;
    }
}
