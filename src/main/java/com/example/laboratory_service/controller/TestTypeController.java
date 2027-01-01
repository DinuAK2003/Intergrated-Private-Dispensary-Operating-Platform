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

import com.example.laboratory_service.entity.TestType;
import com.example.laboratory_service.exception.ResourceNotFoundException;
import com.example.laboratory_service.repository.TestTypeRepository;

@RestController
@RequestMapping("/api/test-types")
@CrossOrigin(origins = "*")
public class TestTypeController {

    private final TestTypeRepository testTypeRepository;

    public TestTypeController(TestTypeRepository testTypeRepository) {
        this.testTypeRepository = testTypeRepository;
    }

    @PostMapping
    public TestType createTestType(@RequestBody TestType testType) {
        return testTypeRepository.save(testType);
    }

    @GetMapping
    public List<TestType> getAllTestTypes() {
        return testTypeRepository.findAll();
    }

    @GetMapping("/{id}")
    public TestType getTestTypeById(@PathVariable Long id) {
        return testTypeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Test type not found"));
    }

    @PutMapping("/{id}")
    public TestType updateTestType(
            @PathVariable Long id,
            @RequestBody TestType updatedTestType) {

        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Test type not found"));

        testType.setTestCode(updatedTestType.getTestCode());
        testType.setTestName(updatedTestType.getTestName());
        testType.setDescription(updatedTestType.getDescription());
        testType.setSampleType(updatedTestType.getSampleType());
        testType.setPrice(updatedTestType.getPrice());
        testType.setTurnaroundTimeHours(updatedTestType.getTurnaroundTimeHours());
        testType.setActive(updatedTestType.isActive());

        return testTypeRepository.save(testType);
    }

    @DeleteMapping("/{id}")
    public String deleteTestType(@PathVariable Long id) {

        TestType testType = testTypeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Test type not found"));

        testTypeRepository.delete(testType);

        return "Test type deleted successfully";
    }
}