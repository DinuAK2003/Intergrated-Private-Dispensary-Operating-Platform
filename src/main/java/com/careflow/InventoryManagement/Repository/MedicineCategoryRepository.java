package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.MedicineCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineCategoryRepository extends JpaRepository<MedicineCategory, Long> {

}
