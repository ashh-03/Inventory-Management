package com.inventoryManagement.inventory_managment.service;

import com.inventoryManagement.inventory_managment.dto.*;
import com.inventoryManagement.inventory_managment.dto.dtoProjection.ProductDtoProjection;
import com.inventoryManagement.inventory_managment.dto.interfaceProjection.ProductInterfaceProjection;
import com.inventoryManagement.inventory_managment.entity.Product;
import com.inventoryManagement.inventory_managment.exception.customException.InsufficientStockException;
import com.inventoryManagement.inventory_managment.exception.customException.ResourceNotFoundException;
import com.inventoryManagement.inventory_managment.repo.ProductRepository;
import com.inventoryManagement.inventory_managment.specification.ProductSpecification;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
//@RequiredArgsConstructor
public class ProductService {


    private final ProductRepository productRepository;

    private final RedisTemplate<String, Object> redisTemplate;

    private final MeterRegistry meterRegistry;


    // create mettrics config separate-------
    //-----this is a counter metrics
    private final Counter productCreatedCounter;

    //-----this is a gauge metrics
    private final AtomicInteger totalInventory;
    private final Gauge inventoryGauge;



    //------------------------OR----------------

    //---------if we created metric config then do this-------

//    private final Counter productCreatedCounter;
//
//    private final AtomicInteger totalInventory;



    public ProductService(
            ProductRepository productRepository, RedisTemplate<String,
                    Object> redisTemplate,
            MeterRegistry meterRegistry, Counter productCreatedCounter, AtomicInteger totalInventory, Gauge inventoryGauge
    ) {

        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
        this.meterRegistry = meterRegistry;
        this.productCreatedCounter = productCreatedCounter;
        this.totalInventory = totalInventory;
        this.inventoryGauge = inventoryGauge;
    }


//-----during testing create product will fail...this need to be inside constructor
//    @PostConstruct
//    public void initMetrics() {
//
//        productCreatedCounter =
//                Counter.builder("products_created_total")
//                        .description("Total products created")
//                        .register(meterRegistry);
//
//        inventoryGauge =
//                Gauge.builder(
//                                "inventory_total_quantity",
//                                totalInventory,
//                                AtomicInteger::get
//                        )
//                        .register(meterRegistry);
//    }

    //-----------------------------------------------------------------------------------------------------

    //----------timed metrics-------------------
    //--------------create product--------------------
    @Timed(
            value = "product.create.time",
            description = "Time taken to create product"
    )
    //------------------------------------------
    @CachePut(value = "products", key = "#result.id")
    public ProductResponse createProduct(
            ProductRequest request
    ){

        log.info(
                "Creating product with name: {}",
                request.getName()
        );

        Product product =
                toEntity(request);

        Product savedProduct =
                productRepository.save(product);

        //-------counter metrics-------
        productCreatedCounter.increment();


        //----------gauge metrics-------
        updateInventoryGauge();
        //-----------------------------------


        //------------------------OR----------------

        //---------if we created metric config then do this-------
//        // Counter
//        productCreatedCounter.increment();
//
//        // Gauge
//        totalInventory.addAndGet(
//                savedProduct.getQuantity()
//        );

        log.info(
                "Product created successfully with id: {}",
                product.getId()
        );

        return toResponse(savedProduct);
    }
    //-----------------------------------------------------------------------------------------------------
    //--------------get product by id--------------------
    @Transactional(readOnly = true)
    @Cacheable(
            value = "products",
            key = "#id"
    )
    public ProductResponse getProductById(Long id){


        System.out.println(
                "Fetching from DB..."
        );

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Product not found"
                                )
                        );

        return toResponse(product);

    }

    //-----------------------------------------------------------------------------------------------------
    //--------------get all product--------------------
    public List<ProductResponse> getAllProducts(){
        return productRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();

    }

    //-----------------------------------------------------------------------------------------------------
    //--------------update product--------------------
    @CacheEvict(
            value = "products",
            key = "#id"
    )
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request
    ){

        Product existingProduct =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Product not found"
                                )
                        );

        existingProduct.setName(
                request.getName()
        );

        existingProduct.setDescription(
                request.getDescription()
        );

        existingProduct.setPrice(
                request.getPrice()
        );

        existingProduct.setQuantity(
                request.getQuantity()
        );

        //----------gauge metrics-------
        updateInventoryGauge();
        //-----------------------------------



        return toResponse(
                productRepository.save(
                        existingProduct
                )
        );
    }

    //-----------------------------------------------------------------------------------------------------
    //--------------delete product--------------------
    @CacheEvict(
            value = "products",
            key = "#id"
    )
    public ResponseEntity<String> deleteProduct(Long id){

        log.warn(
                "Deleting product with id: {}",
                id
        );

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Product not found"
                                )
                        );


        //----------gauge metrics-------
        updateInventoryGauge();
        //-----------------------------------

        productRepository.delete(product);

        log.info(
                "Product deleted successfully with id: {}",
                id
        );

        return ResponseEntity.ok(
                "Product deleted successfully"
        );
    }
    //-----------------------------------------------------------------------------------------------------
    //---------------using distributed locking------------
    //--------------purchase product--------------------
    @Transactional
    public PurchaseResponse purchaseProduct(Long id) {

        log.info(
                "Purchase request received for product id: {}",
                id
        );

        String lockKey = "lock:product:" + id;

        Boolean lockAcquired =
                redisTemplate.opsForValue()
                        .setIfAbsent(lockKey, "locked", Duration.ofSeconds(10));

        if (Boolean.FALSE.equals(lockAcquired)) {
            log.warn(
                    "Purchase blocked because lock already exists for product id: {}",
                    id
            );
            throw new RuntimeException(
                    "Product is currently being purchased. Please try again."
            );
        }

        try {


            Product savedProduct = reduceStock(id, 1);

            //-----------gauge metric---------
            updateInventoryGauge();

            log.info(
                    "Purchase completed for product id: {}, remaining quantity: {}",
                    savedProduct.getId(),
                    savedProduct.getQuantity()
            );

            return new PurchaseResponse(
                    "Purchase successful and remaining product left : "
                            + savedProduct.getQuantity(),
                    savedProduct.getQuantity()
            );

        } finally {
            redisTemplate.delete(lockKey);
        }
    }
    //-----------------------------------------------------------------------------------------------------
    //-------------add stock--------------

    public ProductResponse addStock(
            Long id,
            StockRequest request
    ){

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException(
                                        "Product not found"
                                )
                        );

        product.setQuantity(
                product.getQuantity()
                        + request.getQuantity()
        );

        Product savedProduct =
                productRepository.save(product);

        return toResponse(savedProduct);
    }
    //-----------------------------------------------------------------------------------------------------
    //-----------remove stock-----------

    public ProductResponse removeStock(Long id, StockRequest request) {

        Product savedProduct =
                reduceStock(id, request.getQuantity());

        return toResponse(savedProduct);
    }
    //-----------------------------------------------------------------------------------------------------
    //---------reduce stock---------
    private Product reduceStock(Long id, int quantity) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(
                                () -> new ResourceNotFoundException("Product not found")
                        );

        if (product.getQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock available");
        }

        product.setQuantity(
                product.getQuantity() - quantity
        );

        return productRepository.save(product);
    }
    //-----------------------------------------------------------------------------------------------------
    //-----------low stock products---------

    public List<ProductResponse> getLowStockProducts() {

        List<Product> products =
                productRepository.findLowStockProducts();

        return products.stream()
                .map(this::toResponse)
                .toList();
    }
    //-----------------------------------------------------------------------------------------------------
    //-------------simple jpql return (no projection)

    public List<ProductResponse> searchByName(String name) {

        List<Product> products =
                productRepository.searchByName(name);

        return products.stream()
                .map(this::toResponse)
                .toList();
    }
    //-----------------------------------------------------------------------------------------------------
    //----------------interface projection------
    public List<ProductInterfaceProjection> getProductSummary() {

        return productRepository.getProductSummary();
    }
    //-------------------------------------------
    public List<ProductInterfaceProjection> searchByNameProjected(String name) {

        return productRepository.searchByNameProjected(name);
    }

    //-----------------------------------------------------------------------------------------------------
    //---------------dto projection------------------
    public List<ProductDtoProjection>  findAllProductsProjected() {

        return productRepository.findAllProductsProjected();
    }
//-----------------------------------------------------------------------------------------------------
    //-----------sql native query--------
    //-----------price between-----------
    public List<ProductResponse> getByPriceRange(double min, double max) {

        return productRepository.findByPriceRange(min, max)
                .stream()
                .map(this::toResponse)
                .toList();
    }
    //-----------------------------------------------------------------------------------------------------
    //-------------search product-----------
    public List<ProductResponse> filterProducts(
            String name,
            Double minPrice,
            Double maxPrice,
            Integer quantity
    ) {

        Specification<Product> spec =
                Specification.allOf(ProductSpecification.hasName(name))
                        .and(ProductSpecification.priceGreaterThan(minPrice))
                        .and(ProductSpecification.priceLessThan(maxPrice))
                        .and(ProductSpecification.hasQuantity(quantity));

        List<Product> pro= productRepository.findAll(spec);
        return pro.stream()
                .map(this::toResponse)
                .toList();
    }

    //-----------------------------------------------------------------------------------------------------
    //--------------pagination and sorting--------------
    public Page<ProductResponse> getProducts(
            int page,
            int size,
            String sortBy,
            String direction
    ){

        Sort sort =
                direction.equalsIgnoreCase("desc")
                        ? Sort.by(sortBy).descending()
                        : Sort.by(sortBy).ascending();

        //--------------OR-----------------
//       this is professional approach
//       in this we receive: desc , DESC ,Desc , DeSc it will work if that word means desc
//       Sort.Direction sort;
//        try {
//            sort= Sort.Direction.fromString(direction);
//        }
//        catch (Exception e){
//            sort = Sort.Direction.ASC;
//        }

        //--------------------------------------------------------------

        Pageable pageable =
                PageRequest.of(page, size, sort);

        return productRepository.findAll(pageable)
                .map(this::toResponse);
    }

    //-----------------------------------------------------------------------------------------------------
    //-------------------------bulk operations------------------------------
    //------------update stock--------------
    public String  bulkUpdateStock(int amount) {

         productRepository.bulkUpdateStock(amount);
         return "Products are updated";
    }

    public int deleteOutOfStockProducts(){
       return productRepository.deleteOutOfStockProducts();

    }


    //----------admin check deleted product------
    public List<ProductResponse> findDeletedProducts(){

        return productRepository
                .findDeletedProducts()
                .stream()
                .map(this::toResponse)
                .toList();
    }





    //-----------------------------------------------------------------------------------------------------
    //----------------------helper method-------------------------------
    //------------this is from request to entity
    private Product toEntity(
            ProductRequest request
    ){
        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();
    }

    //-----------this for entity to response
    private ProductResponse toResponse(
            Product product
    ){
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .lowStock(product.getQuantity() <= 5)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

//------------this is a gauge metrics
    private void updateInventoryGauge() {

        int total =
                productRepository.findAll()
                        .stream()
                        .mapToInt(Product::getQuantity)
                        .sum();

        totalInventory.set(total);
    }

}
