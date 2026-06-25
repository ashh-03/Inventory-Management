package com.inventoryManagement.inventory_managment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PurchaseResponse {

    private String message;
    private Integer remainingQuantity;
}