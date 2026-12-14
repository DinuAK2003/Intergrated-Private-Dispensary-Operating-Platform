package com.careflow.InventoryManagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DispansationRequestDTO {
    private long prescriptionId;
    private long dispensedBy;
}
