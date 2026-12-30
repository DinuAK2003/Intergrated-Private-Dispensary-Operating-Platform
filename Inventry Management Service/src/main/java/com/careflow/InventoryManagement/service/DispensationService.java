package com.careflow.InventoryManagement.service;

import com.careflow.InventoryManagement.Repository.DispensationItemsRepository;
import com.careflow.InventoryManagement.Repository.DispensationsRepository;
import com.careflow.InventoryManagement.dto.DispansationRequestDTO;
import com.careflow.InventoryManagement.dto.DispensationResponseDTO;
import com.careflow.InventoryManagement.model.Dispensations;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class DispensationService {

    private final DispensationsRepository dispensationsRepository;

    public DispensationService(DispensationsRepository dispensationsRepository,
            DispensationItemsRepository dispensationItemsRepository) {
        this.dispensationsRepository = dispensationsRepository;
    }

    public DispensationResponseDTO createDispensation(DispansationRequestDTO requestDTO) {

        Dispensations dispensations = new Dispensations();
        dispensations.setPrescription(requestDTO.getPrescriptionId());
        dispensations.setDispensedBy(requestDTO.getDispensedBy());

        Dispensations savedDispensations = dispensationsRepository.save(dispensations);

        DispensationResponseDTO responseDTO = new DispensationResponseDTO();
        responseDTO.setDispensedId(savedDispensations.getDispensedID());
        responseDTO.setDispensedBy(savedDispensations.getDispensedBy());
        responseDTO.setPrescriptionId(savedDispensations.getPrescriptionID());

        return responseDTO;
    }

    public List<DispensationResponseDTO> getAllDispensation() {

        List<Dispensations> dispensations = dispensationsRepository.findAll();

        List<DispensationResponseDTO> responseList = new ArrayList<>();
        for (Dispensations dispensation : dispensations) {
            DispensationResponseDTO responseDTO = new DispensationResponseDTO();
            responseDTO.setDispensedId(dispensation.getDispensedID());
            responseDTO.setDispensedBy(dispensation.getDispensedBy());
            responseDTO.setPrescriptionId(dispensation.getPrescriptionID());

            responseList.add(responseDTO);
        }
        return responseList;
    }

    public DispensationResponseDTO getDispensationByID(Long id) {

        Dispensations dispensations = dispensationsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dispensation not found with ID: " + id));

        DispensationResponseDTO responseDTO = new DispensationResponseDTO();
        responseDTO.setDispensedId(dispensations.getDispensedID());
        responseDTO.setDispensedBy(dispensations.getDispensedBy());
        responseDTO.setPrescriptionId(dispensations.getPrescriptionID());

        return responseDTO;
    }
}
