package com.example.laboratory_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.laboratory_service.entity.ExternalLab;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.ExternalLabRepository;

@RestController
@RequestMapping("/api/external-labs")
@CrossOrigin(origins = "*")
public class ExternalLabController {

    private final ExternalLabRepository externalLabRepository;

    public ExternalLabController(
            ExternalLabRepository externalLabRepository) {
        this.externalLabRepository = externalLabRepository;
    }

    @PostMapping
    public ExternalLab createExternalLab(
            @RequestBody ExternalLab externalLab) {
        return externalLabRepository.save(externalLab);
    }

    @GetMapping
    public List<ExternalLab> getAllExternalLabs() {
        return externalLabRepository.findAll();
    }

    @GetMapping("/{id}")
    public ExternalLab getExternalLabById(@PathVariable Long id) {
        return externalLabRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("External lab not found"));
    }

    @PutMapping("/{id}")
      public ExternalLab updateExternalLab(
        @PathVariable Long id,
        @RequestBody ExternalLab updatedLab) {

        ExternalLab lab = externalLabRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("External lab not found"));

    lab.setLabName(updatedLab.getLabName());
    lab.setContactPerson(updatedLab.getContactPerson());
    lab.setEmail(updatedLab.getEmail());
    lab.setPhone(updatedLab.getPhone());
    lab.setAddress(updatedLab.getAddress());
    lab.setActive(updatedLab.isActive());

    return externalLabRepository.save(lab);
}

@DeleteMapping("/{id}")
   public String deleteExternalLab(@PathVariable Long id) {

    ExternalLab lab = externalLabRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("External lab not found"));

    externalLabRepository.delete(lab);

    return "External lab deleted successfully";
}
}