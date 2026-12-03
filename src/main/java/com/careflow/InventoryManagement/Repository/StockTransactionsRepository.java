package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.StockTransactions;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockTransactionsRepository extends JpaRepository<StockTransactions, Long> {

}
