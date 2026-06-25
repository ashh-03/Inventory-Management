package com.inventoryManagement.inventory_managment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {

    private Long id;

    private String name;

    private String description;

    private Double price;

    private Integer quantity;

    private boolean lowStock;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}


//----------------created using record.......
//@Builder
//public record ProductResponse(
//        Long id ,
//        String name,
//        String description,
//        Double price,
//        Integer quantity
//){}
