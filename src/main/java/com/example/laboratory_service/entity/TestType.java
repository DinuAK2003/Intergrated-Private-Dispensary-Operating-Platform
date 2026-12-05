package com.example.laboratory_service.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "test_types")
@Getter
@Setter
@NoArgsConstructor
public class TestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String testCode;

    @Column(nullable = false)
    private String testName;

    @Column(length = 500)
    private String description;

    private String sampleType;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private Integer turnaroundTimeHours;

    private boolean active = true;
}

