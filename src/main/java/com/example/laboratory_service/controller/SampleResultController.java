package com.example.laboratory_service.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.laboratory_service.dto.SampleResultDTO;
import com.example.laboratory_service.entity.SampleRequestItem;
import com.example.laboratory_service.service.SampleResultService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sample-items")
@CrossOrigin(origins = "*")
public class SampleResultController {

    private final SampleResultService sampleResultService;

    public SampleResultController(
            SampleResultService sampleResultService) {
        this.sampleResultService = sampleResultService;
    }

    @PutMapping("/{id}/result")
    public SampleRequestItem enterResult(
            @PathVariable Long id,
            @Valid @RequestBody SampleResultDTO dto) {

        dto.setSampleRequestItemId(id);

        return sampleResultService.enterResult(dto);
    }
}

