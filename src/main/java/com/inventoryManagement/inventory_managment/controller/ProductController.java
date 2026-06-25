package com.inventoryManagement.inventory_managment.controller;

import com.inventoryManagement.inventory_managment.dto.*;
import com.inventoryManagement.inventory_managment.dto.dtoProjection.ProductDtoProjection;
import com.inventoryManagement.inventory_managment.dto.interfaceProjection.ProductInterfaceProjection;
import com.inventoryManagement.inventory_managment.entity.Product;
import com.inventoryManagement.inventory_managment.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(name = "Product-Controller")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;


    //------------------create product---------------------
    @Operation(summary = "create product" , description = "product creating")

    @PostMapping
    //----------------------------------
    @ResponseStatus(HttpStatus.CREATED)
    //OR use response entity
    public ApiResponse<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request){

        ProductResponse product =
                productService.createProduct(request);


        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .message("Product created successfully")
                .data(product)
                .build();
    }


//------------------get all product------------
    @Operation(summary = "Get All Product" , description = "All Products")
    @GetMapping
    public ApiResponse<List<ProductResponse>> getAllProducts(){

        List<ProductResponse> productResponses =
                productService.getAllProducts();

        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("All Products fetched successfully")
                .data(productResponses)
                .build();
    }



    //-----------get product by id-----------------
    //-------------using ApiResponse that give custom response we decided
    @Operation(summary = "Get Product By Id")
    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getProductById(
            @PathVariable Long id
    ){


        ProductResponse product =
                productService.getProductById(id);

        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .message("Product fetched successfully")
                .data(product)
                .build();
    }



    //----------update product---------------
    @Operation(summary = "update product by id")
    @PutMapping("/{id}")
    public  ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid  @RequestBody ProductRequest request
    ){

        ProductResponse product= productService.updateProduct(id, request);

        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .message("Product updated successfully")
                .data(product)
                .build();


    }


//--------------delete product------------------
    @Operation(summary = "delete product by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<String>
//    ApiResponse<Void>
    deleteProduct(
            @PathVariable Long id
    ){

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                "Product deleted successfully"
        );
    }


    //----------------purchase product------------
//-------------distributed locking testing---------------
    @PostMapping("/{id}/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PurchaseResponse> purchaseProduct(
            @PathVariable Long id
    ) {

        PurchaseResponse product= productService.purchaseProduct(id);

        return ApiResponse.<PurchaseResponse>builder()
                .success(true)
                .message("Product purchased successfully")
                .data(product)
                .build();

    }


    //---------add stock---------------
    @PostMapping("/{id}/stock/add")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> addStock(
            @PathVariable Long id,
            @Valid @RequestBody StockRequest request
    ){

        ProductResponse product =
                productService.addStock(id, request);

        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .message("Stock added successfully")
                .data(product)
                .build();
    }


    //----------remove stock-------------
    @PostMapping("/{id}/stock/remove")
    public ApiResponse<ProductResponse> removeStock(
            @PathVariable Long id,
            @Valid @RequestBody StockRequest request
    ){

        ProductResponse product =
                productService.removeStock(id, request);

        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .message("Stock removed successfully")
                .data(product)
                .build();
    }


    //-------------get low stock product-----------
    @Operation(summary = "Get Low Stock Products")
    @GetMapping("/low-stock")
    public ApiResponse<List<ProductResponse>> getLowStockProducts() {

        List<ProductResponse> products =
                productService.getLowStockProducts();

        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("Low stock products fetched successfully")
                .data(products)
                .build();
    }


    //------------search by name-------------------
    //-------------simple jpql return (no projection)
    @GetMapping("/search")
    public ApiResponse<List<ProductResponse>> searchByName(
            @RequestParam String name
    ){

        List<ProductResponse> result =
                productService.searchByName(name);

        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("Search completed successfully")
                .data(result)
                .build();
    }

    //--------------interface projection-----
    @GetMapping("/projec-inter/getProductSummary")
    public ApiResponse<List<ProductInterfaceProjection>> getProductSummary() {

        return ApiResponse.<List<ProductInterfaceProjection>>builder()
                .success(true)
                .message("Product summary fetched successfully")
                .data(productService.getProductSummary())
                .build();
    }
   //---------------------------------------
    @GetMapping("/projec-inter/searchByNameProjected")
    public ApiResponse<List<ProductInterfaceProjection>> searchByNameProjected(@RequestParam String name) {

        return ApiResponse.<List<ProductInterfaceProjection>>builder()
                .success(true)
                .message("Product summary fetched successfully")
                .data(productService.searchByNameProjected(name))
                .build();
    }
   //--------------------dto projection----------
   @GetMapping("/projec-dto/findAllProductsProjected")
   public ApiResponse<List<ProductDtoProjection>> findAllProductsProjected() {

       return ApiResponse.<List<ProductDtoProjection>>builder()
               .success(true)
               .message("Product summary fetched successfully")
               .data(productService.findAllProductsProjected())
               .build();
   }


    //-------------sql native query
    //-----------search by price between-----------
    @GetMapping("/filter/sql-native/price")
    public ApiResponse<List<ProductResponse>> getByPriceRange(
            @RequestParam double min,
            @RequestParam double max
    ){

        List<ProductResponse> result =
                productService.getByPriceRange(min, max);

        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("Products filtered by price range")
                .data(result)
                .build();
    }

    //---------------search using specification----------------
    @GetMapping("/filter")
    public ApiResponse<List<ProductResponse>>filterProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer quantity
    ) {
        List<ProductResponse> pr=  productService.filterProducts(
                name, minPrice, maxPrice, quantity
        );
        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("Products filtered on given condition")
                .data(pr)
                .build();

    }

    //-----------------pagination and sorting
    @GetMapping("/paginated")
    public PageResponse<ProductResponse> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ){

        Page<ProductResponse> pageResult =
                productService.getProducts(
                        page,
                        size,
                        sortBy,
                        direction
                );


        return PageResponse.<ProductResponse>builder()
                .items(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalPages(pageResult.getTotalPages())
                .totalElements(pageResult.getTotalElements())
                .first(pageResult.isFirst())
                .last(pageResult.isLast())

                .build();
    }

    //----------------bulk update--------------
    @PatchMapping("/bulk-update")
    public String bulkAddStock(@RequestParam int amount){
        return productService.bulkUpdateStock(amount);
    }
    //---------------bulk delete---------------
    @DeleteMapping("/bulk-delete")
    public String deleteOutOfStockProducts(){
        return "number of rows deleted : " + productService.deleteOutOfStockProducts();
    }


    //----------admin check deleted product------
    public  ApiResponse<List<ProductResponse>> findDeletedProducts(){

        List<ProductResponse> productResponses= productService.findDeletedProducts();

        return ApiResponse.<List<ProductResponse>>builder()
                .success(true)
                .message("Products filtered by price range")
                .data(productResponses)
                .build();

    }
}