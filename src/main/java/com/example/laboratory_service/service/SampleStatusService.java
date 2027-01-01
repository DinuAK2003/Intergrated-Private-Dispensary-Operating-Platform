
package com.example.laboratory_service.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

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

    private static final Map<SampleStatus, Set<SampleStatus>> ALLOWED_TRANSITIONS =
            Map.of(
                SampleStatus.REGISTERED,
                Set.of(SampleStatus.COLLECTED, SampleStatus.CANCELLED),

                SampleStatus.COLLECTED,
                Set.of(SampleStatus.SENT, SampleStatus.CANCELLED),

                SampleStatus.SENT,
                Set.of(SampleStatus.COMPLETED, SampleStatus.CANCELLED),

                SampleStatus.COMPLETED,
                Set.of(),

                SampleStatus.CANCELLED,
                Set.of()
            );

    public SampleStatusService(
            SampleRequestRepository sampleRequestRepository) {
        this.sampleRequestRepository = sampleRequestRepository;
    }

    @Transactional
    public SampleRequest updateStatus(Long id, SampleStatusUpdateDTO dto) {

        SampleRequest request = sampleRequestRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sample request not found"));

        SampleStatus currentStatus = request.getStatus();
        SampleStatus newStatus = dto.getStatus();

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "New status cannot be null");
        }

        if (!ALLOWED_TRANSITIONS
                .get(currentStatus)
                .contains(newStatus)) {

            throw new IllegalArgumentException(
                    "Invalid status transition: "
                    + currentStatus + " -> " + newStatus);
        }

        if (newStatus == SampleStatus.COMPLETED) {

           boolean allItemsCompleted =
            !request.getItems().isEmpty()
            && request.getItems().stream()
                    .allMatch(item -> item.isCompleted());

       if (!allItemsCompleted || !request.isReportReady()) {
         throw new IllegalArgumentException(
            "Cannot complete sample request. "
            + "All test items must be completed and report must be ready.");
}
}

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
