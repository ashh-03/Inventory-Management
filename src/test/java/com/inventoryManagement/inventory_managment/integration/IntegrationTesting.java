//package com.inventoryManagement.inventory_managment.integration;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.inventoryManagement.inventory_managment.dto.ProductRequest;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.http.MediaType;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest(  properties = {
//        "spring.cache.type=none"
//})
//@AutoConfigureMockMvc
//@ActiveProfiles("test")
//class ProductIntegrationTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @MockitoBean
//    private org.springframework.cache.CacheManager cacheManager;
//
//    @MockitoBean
//    private RedisConnectionFactory redisConnectionFactory;
//
//    @MockitoBean
//    private RedisTemplate<String, Object> redisTemplate;
//
//    @Test
//    void shouldCreateAndFetchProduct() throws Exception {
//
//        ProductRequest request =
//                ProductRequest.builder()
//                        .name("Laptop")
//                        .description("Gaming Laptop")
//                        .price(50000.0)
//                        .quantity(10)
//                        .build();
//
//        String response =
//                mockMvc.perform(
//                                post("/products")
//                                        .contentType(MediaType.APPLICATION_JSON)
//                                        .content(
//                                                objectMapper.writeValueAsString(request)
//                                        )
//                        )
//                        .andExpect(status().isCreated())
//                        .andReturn()
//                        .getResponse()
//                        .getContentAsString();
//
//        Long id= objectMapper.readTree(response).get("data").get("id").asLong();
//
//        mockMvc.perform(
//                        get("/products/"+id)
//                )
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.data.name").value("Laptop"))
//                .andExpect(jsonPath("$.data.price").value(50000.0));
//    }
//}