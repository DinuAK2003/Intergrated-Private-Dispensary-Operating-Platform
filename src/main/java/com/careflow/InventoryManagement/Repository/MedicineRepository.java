package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

}
