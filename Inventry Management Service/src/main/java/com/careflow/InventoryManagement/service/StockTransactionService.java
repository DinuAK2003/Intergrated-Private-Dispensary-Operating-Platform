package com.careflow.InventoryManagement.service;

import com.careflow.InventoryManagement.model.StockTransactions;
import com.careflow.InventoryManagement.model.Medicine;
import com.careflow.InventoryManagement.Repository.StockTransactionsRepository;
import com.careflow.InventoryManagement.Repository.MedicineRepository;
import com.careflow.InventoryManagement.dto.StockTransactionRequestDTO;
import com.careflow.InventoryManagement.dto.StockTransactionResponseDTO;

import org.springframework.stereotype.Service;

@Service
public class StockTransactionService {

    private final StockTransactionsRepository stockTransactionsRepository;
    private final MedicineRepository medicineRepository;

    public StockTransactionService(StockTransactionsRepository stockTransactionsRepository,
            MedicineRepository medicineRepository) {
        this.stockTransactionsRepository = stockTransactionsRepository;
        this.medicineRepository = medicineRepository;
    }

    public StockTransactionResponseDTO createStockTransaction(StockTransactionRequestDTO requestDTO) {

        Medicine medicine = medicineRepository.findById(requestDTO.getMedicine_id())
                .orElseThrow(() -> new RuntimeException("Medicine not found."));

        StockTransactions transactions = new StockTransactions();
        transactions.setMedicine(medicine);
        transactions.setType(requestDTO.getTypes());
        transactions.setQuantity(requestDTO.getQuantity());

        StockTransactions savedTransaction = stockTransactionsRepository.save(transactions);

        StockTransactionResponseDTO responseDTO = new StockTransactionResponseDTO();
        responseDTO.setTransaction_id(savedTransaction.getTransactionID());
        responseDTO.setMedicine_id(medicine.getMedicineID());
        responseDTO.setMedicine_name(medicine.getMedicineName());
        responseDTO.setType(savedTransaction.getType());
        responseDTO.setQuantity(savedTransaction.getQuantity());

        return responseDTO;
    }

    public StockTransactionResponseDTO getStockTransactionByID(Long id) {

        StockTransactions transaction = stockTransactionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock transaction not found with ID " + id));

        StockTransactionResponseDTO responseDTO = new StockTransactionResponseDTO();
        responseDTO.setTransaction_id(transaction.getTransactionID());
        responseDTO.setMedicine_id(transaction.getMedicine().getMedicineID());
        responseDTO.setMedicine_name(transaction.getMedicine().getMedicineName());
        responseDTO.setType(transaction.getType());
        responseDTO.setQuantity(transaction.getQuantity());

        return responseDTO;
    }
}
