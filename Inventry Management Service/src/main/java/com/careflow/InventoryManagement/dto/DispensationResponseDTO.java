package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DispensationResponseDTO {

    private long dispensedId;
    private long prescriptionId;
    private long dispensedBy;
}