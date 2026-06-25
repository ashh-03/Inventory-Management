package com.inventoryManagement.inventory_managment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.inventoryManagement.inventory_managment.dto.ProductRequest;
import com.inventoryManagement.inventory_managment.dto.ProductResponse;
import com.inventoryManagement.inventory_managment.dto.PurchaseResponse;
import com.inventoryManagement.inventory_managment.dto.StockRequest;
import com.inventoryManagement.inventory_managment.exception.customException.ResourceNotFoundException;
import com.inventoryManagement.inventory_managment.service.ProductService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;


import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldCreateProductSuccessfully() throws Exception {

        ProductRequest request =
                ProductRequest.builder()
                        .name("Laptop")
                        .description("Gaming Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        ProductResponse response =
                ProductResponse.builder()
                        .id(1L)
                        .name("Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        when(productService.createProduct(any(ProductRequest.class)))
                .thenReturn(response);

        mockMvc.perform(
                        post("/products")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                //-----use this if dont want add response status in controller method----
                //.andExpect(status().isOk())
                //---otherwise add and use this...best approach
                .andExpect(status().isCreated())
                //-------you see $.data.id because id name and other data is inside data..
                //-------as per the return type output..check controller output...
                //-----otherwise it will be like this..."$.id"
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }

    @Test
    void shouldReturnProductById() throws Exception {

        ProductResponse response =
                ProductResponse.builder()
                        .id(1L)
                        .name("Laptop")
                        .price(50000.0)
                        .quantity(10)
                        .build();

        when(productService.getProductById(1L))
                .thenReturn(response);

        mockMvc.perform(
                        get("/products/1")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }


    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {

        when(productService.getProductById(1L))
                .thenThrow(
                        new ResourceNotFoundException(
                                "Product not found"
                        )
                );

        mockMvc.perform(
                        get("/products/1")
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllProducts() throws Exception {

        List<ProductResponse> responses =
                List.of(
                        ProductResponse.builder()
                                .id(1L)
                                .name("Laptop")
                                .build(),

                        ProductResponse.builder()
                                .id(2L)
                                .name("Phone")
                                .build()
                );

        when(productService.getAllProducts())
                .thenReturn(responses);

        mockMvc.perform(
                        get("/products")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
    }


    @Test
    void shouldUpdateProductSuccessfully() throws Exception {

        ProductRequest request =
                ProductRequest.builder()
                        .name("Updated Laptop")
                        .price(60000.0)
                        .quantity(20)
                        .build();

        ProductResponse response =
                ProductResponse.builder()
                        .id(1L)
                        .name("Updated Laptop")
                        .price(60000.0)
                        .quantity(20)
                        .build();

        when(
                productService.updateProduct(
                        eq(1L),
                        any(ProductRequest.class)
                )
        ).thenReturn(response);

        mockMvc.perform(
                        put("/products/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name")
                        .value("Updated Laptop"));
    }

    @Test
    void shouldDeleteProductSuccessfully() throws Exception {

        when(productService.deleteProduct(1L))
                .thenReturn(
                        ResponseEntity.ok(
                                "Product deleted successfully"
                        )
                );

        mockMvc.perform(
                        delete("/products/1")
                )
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Product deleted successfully"));
    }

    @Test
    void shouldPurchaseProductSuccessfully() throws Exception {

        PurchaseResponse response =
                new PurchaseResponse(
                        "Purchase successful",
                        9
                );

        when(productService.purchaseProduct(1L))
                .thenReturn(response);

        mockMvc.perform(
                        post("/products/1/purchase")
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.remainingQuantity")
                        .value(9));
    }

    @Test
    void shouldAddStockSuccessfully() throws Exception {

        StockRequest request =
                new StockRequest(10);

        ProductResponse response =
                ProductResponse.builder()
                        .id(1L)
                        .quantity(20)
                        .build();

        when(
                productService.addStock(
                        eq(1L),
                        any(StockRequest.class)
                )
        ).thenReturn(response);

        mockMvc.perform(
                        post("/products/1/stock/add")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.quantity")
                        .value(20));
    }

    @Test
    void shouldRemoveStockSuccessfully() throws Exception {

        StockRequest request =
                new StockRequest(5);

        ProductResponse response =
                ProductResponse.builder()
                        .id(1L)
                        .quantity(5)
                        .build();

        when(
                productService.removeStock(
                        eq(1L),
                        any(StockRequest.class)
                )
        ).thenReturn(response);

        mockMvc.perform(
                        post("/products/1/stock/remove")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity")
                        .value(5));
    }
}