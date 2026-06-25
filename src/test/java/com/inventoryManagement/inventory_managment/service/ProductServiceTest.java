package com.inventoryManagement.inventory_managment.service;

import com.inventoryManagement.inventory_managment.dto.ProductRequest;
import com.inventoryManagement.inventory_managment.dto.ProductResponse;
import com.inventoryManagement.inventory_managment.dto.StockRequest;
import com.inventoryManagement.inventory_managment.entity.Product;
import com.inventoryManagement.inventory_managment.exception.customException.InsufficientStockException;
import com.inventoryManagement.inventory_managment.exception.customException.ResourceNotFoundException;
import com.inventoryManagement.inventory_managment.repo.ProductRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter productCreatedCounter;

    @Mock
    private AtomicInteger totalInventory;

    @Mock
    private Gauge inventoryGauge;

    @InjectMocks
    private ProductService productService;



    //-----------get all product------------------------------
    @Test
    void shouldReturnAllProducts() {

        Product product1 = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(50000.0)
                .quantity(10)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .name("Mouse")
                .price(500.0)
                .quantity(20)
                .build();

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        List<ProductResponse> response =
                productService.getAllProducts();

        assertEquals(2, response.size());

        verify(productRepository)
                .findAll();
    }



    //---------get product by id-------------------------------------------
    //-----------Success case------------
    @Test
    void shouldReturnProductWhenIdExists() {

        Product product =
                Product.builder()
                        .id(1L)
                        .name("Laptop")
                        .description("Gaming Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        when(
                productRepository.findById(1L)
        ).thenReturn(
                Optional.of(product)
        );

        ProductResponse response =
                productService.getProductById(1L);

        assertNotNull(response);

        assertEquals(
                "Laptop",
                response.getName()
        );

        assertEquals(
                50000.0,
                response.getPrice()
        );

        verify(productRepository)
                .findById(1L);
    }

    //-----------Failure Case----------
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(
                productRepository.findById(1L)
        ).thenReturn(
                Optional.empty()
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(1L)
        );

        verify(productRepository)
                .findById(1L);
    }

    //-----------------create product-------------------------------------
    @Test
    void shouldCreateProductSuccessfully() {

        ProductRequest request =
                ProductRequest.builder()
                        .name("Laptop")
                        .description("Gaming Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        Product savedProduct =
                Product.builder()
                        .id(1L)
                        .name("Laptop")
                        .description("Gaming Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        when(
                productRepository.save(any(Product.class))
        ).thenReturn(savedProduct);

        ProductResponse response =
                productService.createProduct(request);

        assertNotNull(response);

        assertEquals(
                "Laptop",
                response.getName()
        );

        assertEquals(
                50000.0,
                response.getPrice()
        );

        verify(productRepository)
                .save(any(Product.class));
    }

    //--------------------update product---------------------------------------
    //---------------success case------
    @Test
    void shouldUpdateProductSuccessfully() {

        Product existingProduct =
                Product.builder()
                        .id(1L)
                        .name("Laptop")
                        .description("Old")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        ProductRequest request =
                ProductRequest.builder()
                        .name("Updated Laptop")
                        .description("Gaming Laptop")
                        .price(60000.0)
                        .quantity(15)
                        .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(any(Product.class)))
                .thenReturn(existingProduct);

        when(productRepository.findAll())
                .thenReturn(List.of(existingProduct));

        ProductResponse response =
                productService.updateProduct(1L, request);

        assertEquals(
                "Updated Laptop",
                response.getName()
        );

        verify(productRepository)
                .save(existingProduct);
    }
    //--------faliure case------------
    @Test
    void shouldThrowExceptionWhenUpdatingMissingProduct() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ProductRequest request =
                ProductRequest.builder()
                        .name("Laptop")
                        .build();

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(1L, request)
        );
    }

    //--------------------------delete product------------------------------
    //-----------success case-----
    @Test
    void shouldDeleteProductSuccessfully() {

        Product product =
                Product.builder()
                        .id(1L)
                        .name("Laptop")
                        .quantity(10)
                        .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.findAll())
                .thenReturn(List.of());

        ResponseEntity<String> response =
                productService.deleteProduct(1L);

        assertEquals(
                "Product deleted successfully",
                response.getBody()
        );

        verify(productRepository)
                .delete(product);
    }

    //-----------failure case-----
    @Test
    void shouldThrowExceptionWhenDeletingMissingProduct() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deleteProduct(1L)
        );
    }

    //-------------------add stock--------------
    @Test
    void shouldAddStockSuccessfully() {

        Product product =
                Product.builder()
                        .id(1L)
                        .quantity(10)
                        .build();

        StockRequest request =
                new StockRequest(5);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponse response =
                productService.addStock(1L, request);

        assertEquals(
                15,
                product.getQuantity()
        );

        verify(productRepository)
                .save(product);
    }

    //------------------------remove stock-------------------
    //--------success case--------
    @Test
    void shouldRemoveStockSuccessfully() {

        Product product =
                Product.builder()
                        .id(1L)
                        .quantity(10)
                        .build();

        StockRequest request =
                new StockRequest(3);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponse response =
                productService.removeStock(1L, request);

        assertEquals(
                7,
                product.getQuantity()
        );
    }

    //------insuffcient stock-------
    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {

        Product product =
                Product.builder()
                        .id(1L)
                        .quantity(2)
                        .build();

        StockRequest request =
                new StockRequest(5);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                InsufficientStockException.class,
                () -> productService.removeStock(1L, request)
        );
    }

}
