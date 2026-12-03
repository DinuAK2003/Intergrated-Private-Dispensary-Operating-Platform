package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.DispensationItems;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispensationItemsRepository extends JpaRepository<DispensationItems, Long> {

}