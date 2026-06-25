package com.inventoryManagement.inventory_managment;

import com.inventoryManagement.inventory_managment.dto.ApiResponse;

public class Test {
    public static void main(String[] args) {
        ApiResponse <String> res = ApiResponse.<String>builder()
                .success(true)
                .message("test")
                .data("hello")
                .build();
        System.out.println(res);
    }
}
