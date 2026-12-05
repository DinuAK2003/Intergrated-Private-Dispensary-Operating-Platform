package com.example.laboratory_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.laboratory_service.entity.TestType;

public interface TestTypeRepository
        extends JpaRepository<TestType, Long> {

    Optional<TestType> findByTestCode(String testCode);

    List<TestType> findByActiveTrue();

}

