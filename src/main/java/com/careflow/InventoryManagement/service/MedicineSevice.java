package com.careflow.InventoryManagement.service;

import com.careflow.InventoryManagement.model.Medicine;
import com.careflow.InventoryManagement.model.MedicineCategory;
import com.careflow.InventoryManagement.Repository.MedicineRepository;
import com.careflow.InventoryManagement.Repository.MedicineCategoryRepository;
import com.careflow.InventoryManagement.dto.MedicineRequestDTO;
import com.careflow.InventoryManagement.dto.MedicineResponseDTO;

import org.springframework.stereotype.Service;

@Service
public class MedicineSevice {

    private final MedicineRepository medicineRepository;
    private final MedicineCategoryRepository medicineCategoryRepository;

    public MedicineSevice(MedicineRepository medicineRepository,
            MedicineCategoryRepository medicineCategoryRepository) {

        this.medicineRepository = medicineRepository;
        this.medicineCategoryRepository = medicineCategoryRepository;
    }

    public MedicineResponseDTO createMedicine(MedicineRequestDTO requestDTO) {

        MedicineCategory category = medicineCategoryRepository.findById(requestDTO.getCategory_id())
                .orElseThrow(() -> new RuntimeException("Category not found."));

        Medicine medicine = new Medicine();

        medicine.setMedicineName(requestDTO.getMedicine_name());
        medicine.setMedicineCategory(category);
        medicine.setUnitPrice(requestDTO.getUnit_price());
        medicine.setReOrderLevel(requestDTO.getReorder_level());

        Medicine savedMedicine = medicineRepository.save(medicine);

        MedicineResponseDTO responseDTO = new MedicineResponseDTO();
        responseDTO.setCategory_id(category.getCategoryID());
        responseDTO.setCategory_name(category.getCategoryName());
        responseDTO.setMedicine_id(savedMedicine.getMedicineID());
        responseDTO.setMedicine_name(savedMedicine.getMedicineName());
        responseDTO.setUnit_price(savedMedicine.getUnitPrice());
        responseDTO.setReorder_level(savedMedicine.getReoderLevel());

        return responseDTO;

    }
}
