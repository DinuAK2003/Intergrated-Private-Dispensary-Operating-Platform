package com.example.laboratory_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.laboratory_service.entity.SampleRequestItem;

public interface SampleRequestItemRepository
        extends JpaRepository<SampleRequestItem, Long> {

    List<SampleRequestItem> findBySampleRequestId(Long sampleRequestId);

    List<SampleRequestItem> findByCompletedFalse();

}

