package com.inventoryManagement.inventory_managment.exception.customException;

public class InsufficientStockException
        extends RuntimeException {

    public InsufficientStockException(
            String message
    ){
        super(message);
    }
}