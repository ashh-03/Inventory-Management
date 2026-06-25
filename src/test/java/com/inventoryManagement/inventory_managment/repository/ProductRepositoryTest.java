package com.inventoryManagement.inventory_managment.repository;


import com.inventoryManagement.inventory_managment.config.JpaAuditConfig;


import com.inventoryManagement.inventory_managment.dto.dtoProjection.ProductDtoProjection;
import com.inventoryManagement.inventory_managment.dto.interfaceProjection.ProductInterfaceProjection;
import com.inventoryManagement.inventory_managment.entity.Product;
import com.inventoryManagement.inventory_managment.repo.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(JpaAuditConfig.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;





    @Test
    void shouldReturnLowStockProducts() {

        Product laptop =
                Product.builder()
                        .name("Laptop")
                        .quantity(3)
                        .price(50000.0)
                        .build();

        Product phone =
                Product.builder()
                        .name("Phone")
                        .quantity(10)
                        .price(20000.0)
                        .build();

        productRepository.save(laptop);
        productRepository.save(phone);

        List<Product> result =
                productRepository.findLowStockProducts();

        assertEquals(1, result.size());

        assertEquals(
                "Laptop",
                result.get(0).getName()
        );
    }


    @Test
    void shouldSearchProductsByName() {

        Product laptop =
                Product.builder()
                        .name("Gaming Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        Product mouse =
                Product.builder()
                        .name("Mouse")
                        .price(500.0)
                        .quantity(20)
                        .build();

        productRepository.save(laptop);
        productRepository.save(mouse);

        List<Product> result =
                productRepository.searchByName("Laptop");

        assertEquals(1, result.size());

        assertTrue(
                result.get(0)
                        .getName()
                        .contains("Laptop")
        );
    }

    @Test
    void shouldReturnProductsWithinPriceRange() {

        Product laptop =
                Product.builder()
                        .name("Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        Product mouse =
                Product.builder()
                        .name("Mouse")
                        .price(500.0)
                        .quantity(20)
                        .build();

        productRepository.save(laptop);
        productRepository.save(mouse);

        List<Product> result =
                productRepository.findByPriceRange(
                        1000,
                        60000
                );

        assertEquals(1, result.size());

        assertEquals(
                "Laptop",
                result.get(0).getName()
        );
    }

    @Test
    void shouldReturnProjectedProducts() {

        Product product =
                Product.builder()
                        .name("Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        productRepository.save(product);

        List<ProductInterfaceProjection> result =
                productRepository.getProductSummary();

        assertFalse(result.isEmpty());

        assertEquals(
                "Laptop",
                result.get(0).getName()
        );
    }

    @Test
    void shouldReturnDtoProjection() {

        Product product =
                Product.builder()
                        .name("Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        productRepository.save(product);

        List<ProductDtoProjection> result =
                productRepository.findAllProductsProjected();

        assertFalse(result.isEmpty());

        assertEquals(
                "Laptop",
                result.get(0).getName()
        );
    }

    @Test
    void shouldBulkUpdateStock() {

        Product laptop =
                Product.builder()
                        .name("Laptop")
                        .quantity(10)
                        .price(50000.0)
                        .build();

        productRepository.save(laptop);

        productRepository.bulkUpdateStock(5);

        Product updated =
                productRepository.findAll()
                        .get(0);

        assertEquals(
                15,
                updated.getQuantity()
        );
    }

    @Test
    void shouldDeleteOutOfStockProducts() {

        Product product1 =
                Product.builder()
                        .name("Laptop")
                        .quantity(0)
                        .price(50000.0)
                        .build();

        Product product2 =
                Product.builder()
                        .name("Mouse")
                        .quantity(10)
                        .price(500.0)
                        .build();

        productRepository.save(product1);
        productRepository.save(product2);

        int deleted =
                productRepository.deleteOutOfStockProducts();

        assertEquals(1, deleted);
    }

    @Test
    void shouldReturnDeletedProducts() {

        Product product =
                Product.builder()
                        .name("Laptop")
                        .deleted(true)
                        .quantity(10)
                        .price(50000.0)
                        .build();

        productRepository.save(product);

        List<Product> result =
                productRepository.findDeletedProducts();

        assertEquals(1, result.size());
    }

}