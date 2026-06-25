package com.inventoryManagement.inventory_managment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
//import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.Where;

//-----------soft delete without using @SoftDelete annotation
@SQLDelete(
        sql = "UPDATE products SET deleted = true WHERE id = ?"
)
@Where(clause = "deleted = false")
//------------------------------------------------------------------
//--------------usinf soft delete-----------------
//@SoftDelete

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private Double price;

    private Integer quantity;

    private boolean deleted = false;
}