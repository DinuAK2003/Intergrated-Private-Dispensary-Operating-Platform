package com.careflow.InventoryManagement.Repository;

import com.careflow.InventoryManagement.model.StockTransactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockTransactionsRepository extends JpaRepository<StockTransactions, Long> {

    @Query(value = """
            SELECT COALESCE(
                SUM(
                    CASE
                        WHEN type = 'STOCK_IN' THEN quantity
                        WHEN type IN ('DISPENSED', 'EXPIRED') THEN -quantity
                        ELSE 0
                    END
                ), 0
            )
            FROM Stock_Transactions
            WHERE medicine_id = :medicineId
            """, nativeQuery = true)
    Long calculateAvailableStock(@Param("medicineId") Long medicineId);
}
