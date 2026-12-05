package com.example.laboratory_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.laboratory_service.entity.ExternalLab;

public interface ExternalLabRepository
        extends JpaRepository<ExternalLab, Long> {

    List<ExternalLab> findByActiveTrue();

}

