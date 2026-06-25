package com.inventoryManagement.inventory_managment.dto.dtoProjection;


 import lombok.AllArgsConstructor;
 import lombok.Data;
 import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDtoProjection {

    private Long id;
    private String name;
    private Double price;
    private Integer quantity;
}
