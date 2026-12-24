package com.careflow.InventoryManagement.service;

import com.careflow.InventoryManagement.model.Medicine;
import com.careflow.InventoryManagement.model.MedicineCategory;
import com.careflow.InventoryManagement.Repository.MedicineRepository;
import com.careflow.InventoryManagement.Repository.MedicineCategoryRepository;
import com.careflow.InventoryManagement.dto.MedicineRequestDTO;
import com.careflow.InventoryManagement.dto.MedicineResponseDTO;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final MedicineCategoryRepository medicineCategoryRepository;

    public MedicineService(MedicineRepository medicineRepository,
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

    public List<MedicineResponseDTO> getAllMedicine() {

        List<Medicine> medicines = medicineRepository.findAll();
        List<MedicineResponseDTO> responseList = new ArrayList<>();

        for (Medicine medicine : medicines) {
            MedicineResponseDTO responseDTO = new MedicineResponseDTO();

            responseDTO.setMedicine_id(medicine.getMedicineID());
            responseDTO.setMedicine_name(medicine.getMedicineName());
            responseDTO.setCategory_id(medicine.getMedicineCategory().getCategoryID());
            responseDTO.setCategory_name(medicine.getMedicineCategory().getCategoryName());
            responseDTO.setUnit_price(medicine.getUnitPrice());
            responseDTO.setReorder_level(medicine.getReoderLevel());

            responseList.add(responseDTO);
        }
        return responseList;
    }

    public MedicineResponseDTO getMedicineByID(Long id) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found with ID: " + id));

        MedicineResponseDTO responseDTO = new MedicineResponseDTO();

        responseDTO.setMedicine_id(medicine.getMedicineID());
        responseDTO.setMedicine_name(medicine.getMedicineName());
        responseDTO.setCategory_id(medicine.getMedicineCategory().getCategoryID());
        responseDTO.setCategory_name(medicine.getMedicineCategory().getCategoryName());
        responseDTO.setUnit_price(medicine.getUnitPrice());
        responseDTO.setReorder_level(medicine.getReoderLevel());

        return responseDTO;
    }

    public MedicineResponseDTO updateMedicine(Long id, MedicineRequestDTO requestDTO) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found with ID."));

        MedicineCategory category = medicineCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found."));

        medicine.setMedicineName(requestDTO.getMedicine_name());
        medicine.setMedicineCategory(category);
        medicine.setUnitPrice(requestDTO.getUnit_price());
        medicine.setReOrderLevel(requestDTO.getReorder_level());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        MedicineResponseDTO responseDTO = new MedicineResponseDTO();

        responseDTO.setMedicine_id(updatedMedicine.getMedicineID());
        responseDTO.setMedicine_name(updatedMedicine.getMedicineName());
        responseDTO.setCategory_id(category.getCategoryID());
        responseDTO.setCategory_name(category.getCategoryName());
        responseDTO.setUnit_price(updatedMedicine.getUnitPrice());
        responseDTO.setReorder_level(updatedMedicine.getReoderLevel());

        return responseDTO;
    }

    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not with ID:" + id));

        medicineRepository.delete(medicine);
    }
}
