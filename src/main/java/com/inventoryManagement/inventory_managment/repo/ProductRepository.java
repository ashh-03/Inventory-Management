package com.inventoryManagement.inventory_managment.repo;

import com.inventoryManagement.inventory_managment.dto.ProductResponse;
import com.inventoryManagement.inventory_managment.dto.dtoProjection.ProductDtoProjection;
import com.inventoryManagement.inventory_managment.dto.interfaceProjection.ProductInterfaceProjection;
import com.inventoryManagement.inventory_managment.entity.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long> , JpaSpecificationExecutor<Product> {


    @Query("SELECT p FROM Product p WHERE p.quantity <= 5")
    List<Product> findLowStockProducts();

    //-------------simple jpql return (no projection)
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> searchByName(@Param("name") String name);



    //-----------interface projection----
    @Query("SELECT p.id as id, p.name as name, p.price as price FROM" +
            " Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ProductInterfaceProjection> searchByNameProjected(@Param("name") String name);
    //----------------------------------
    @Query("""
    SELECT p.id as id, p.name as name, p.price as price FROM Product p """)
    List<ProductInterfaceProjection> getProductSummary();

    //------------dto projection-------
    @Query("""
SELECT new com.inventoryManagement.inventory_managment.dto.dtoProjection.ProductDtoProjection(
    p.id,
    p.name,
    p.price,
    p.quantity
)
FROM Product p
""")
    List<ProductDtoProjection> findAllProductsProjected();


    //-----------price between-----------
    //---------jpql query-------
//    @Query("""
//    SELECT p
//    FROM Product p
//    WHERE p.price BETWEEN :min AND :max
//""")
//    List<Product> findByPriceRange(
//            @Param("min") double min,
//            @Param("max") double max
//    );
    //----------sql query--------
    @Query(value = "SELECT * FROM products WHERE price BETWEEN :min AND :max", nativeQuery = true)
    List<Product> findByPriceRange(@Param("min") double min, @Param("max") double max);


    //---------pagination - sorting---------
    Page<Product> findAll(Pageable pageable);

    //-------------------bulk operations------------------
    //---------bulk updates----
    @Transactional
    @Modifying( clearAutomatically = true,
            flushAutomatically = true)
    @Query("UPDATE Product p SET p.quantity = p.quantity + :amount")
    int bulkUpdateStock(@Param("amount") int amount);

    //--------bulk delete-------
    @Modifying( clearAutomatically = true,
            flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM Product p WHERE p.quantity = 0 ")
    int deleteOutOfStockProducts();

    //---------------use for admin to check soft delete-------------
    @Query(
            value = " SELECT * FROM products WHERE deleted = true ",
            nativeQuery = true
    )
    List<Product> findDeletedProducts();

}