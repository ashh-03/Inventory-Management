package com.inventoryManagement.inventory_managment.exception.customException;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message){
        super(message);
    }

}
