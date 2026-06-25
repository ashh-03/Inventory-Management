package com.inventoryManagement.inventory_managment.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockRequest {

    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
}