package com.careflow.InventoryManagement.service;

import com.careflow.InventoryManagement.model.MedicineCategory;
import com.careflow.InventoryManagement.Repository.MedicineCategoryRepository;
import com.careflow.InventoryManagement.dto.MedicineCategoryRequestDTO;
import com.careflow.InventoryManagement.dto.MedicineCategoryResponseDTO;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class MedicineCategoryService {
    private final MedicineCategoryRepository medicineCategoryRepository;

    public MedicineCategoryService(MedicineCategoryRepository medicineCategoryRepository) {
        this.medicineCategoryRepository = medicineCategoryRepository;
    }

    public MedicineCategoryResponseDTO createCategory(MedicineCategoryRequestDTO requestDTO) {

        MedicineCategory category = new MedicineCategory();
        category.setCategoryName(requestDTO.getCategory_name());

        MedicineCategory savedCategory = medicineCategoryRepository.save(category);

        MedicineCategoryResponseDTO responseDTO = new MedicineCategoryResponseDTO();
        responseDTO.setCategory_id(savedCategory.getCategoryID());
        responseDTO.setCategory_name(savedCategory.getCategoryName());

        return responseDTO;
    }

    public List<MedicineCategoryResponseDTO> getAllCategories() {
        List<MedicineCategory> categories = medicineCategoryRepository.findAll();
        List<MedicineCategoryResponseDTO> responseList = new ArrayList<>();

        for (MedicineCategory category : categories) {
            MedicineCategoryResponseDTO responseDTO = new MedicineCategoryResponseDTO();
            responseDTO.setCategory_id(category.getCategoryID());
            responseDTO.setCategory_name(category.getCategoryName());

            responseList.add(responseDTO);
        }
        return responseList;
    }

    public MedicineCategoryResponseDTO getCategoryById(long id) {
        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));

        MedicineCategoryResponseDTO responseDTO = new MedicineCategoryResponseDTO();
        responseDTO.setCategory_id(category.getCategoryID());
        responseDTO.setCategory_name(category.getCategoryName());

        return responseDTO;
    }

    public MedicineCategoryResponseDTO updateCategory(long id, MedicineCategoryRequestDTO requestDTO) {

        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));
        category.setCategoryName(requestDTO.getCategory_name());

        MedicineCategory updatedCategory = medicineCategoryRepository.save(category);

        MedicineCategoryResponseDTO responseDTO = new MedicineCategoryResponseDTO();
        responseDTO.setCategory_id(updatedCategory.getCategoryID());
        responseDTO.setCategory_name(updatedCategory.getCategoryName());

        return responseDTO;
    }

    public void deleteMedicineCategory(long id) {

        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));

        medicineCategoryRepository.delete(category);
    }

}
