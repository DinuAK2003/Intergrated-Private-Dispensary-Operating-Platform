package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.StockTransactionTypes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionTypeRepository extends JpaRepository<StockTransactionTypes, Long> {

}
