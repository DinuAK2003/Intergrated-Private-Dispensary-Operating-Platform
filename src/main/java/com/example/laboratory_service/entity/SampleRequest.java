package com.example.laboratory_service.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.laboratory_service.enums.SampleRequestType;
import com.example.laboratory_service.enums.SampleStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sample_requests")
@Getter
@Setter
@NoArgsConstructor
public class SampleRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String requestCode;

    @Column(nullable = false)
    private Long patientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SampleRequestType requestType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SampleStatus status = SampleStatus.REGISTERED;

    private Long orderedBy;

    private LocalDateTime requestedAt;

    private LocalDateTime collectedAt;

    private LocalDateTime completedAt;

    private boolean reportReady = false;

    @OneToMany(
        mappedBy = "sampleRequest",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<SampleRequestItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
    }
}

