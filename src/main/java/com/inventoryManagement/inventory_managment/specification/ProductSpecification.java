package com.inventoryManagement.inventory_managment.specification;

import com.inventoryManagement.inventory_managment.entity.Product;
import org.springframework.data.jpa.domain.Specification;





public class ProductSpecification {

    // Filter by name (LIKE search)
    public static Specification<Product> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.isEmpty()) {
                return null;
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")),
                    "%" + name.toLowerCase() + "%"
            );
        };
    }

    // Filter by price range (min)
    public static Specification<Product> priceGreaterThan(Double minPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minPrice == null) {
                return null;
            }
            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("price"),
                    minPrice
            );
        };
    }

    // Filter by price range (max)
    public static Specification<Product> priceLessThan(Double maxPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxPrice == null) {
                return null;
            }
            return criteriaBuilder.lessThanOrEqualTo(
                    root.get("price"),
                    maxPrice
            );
        };
    }

    // Filter by quantity
    public static Specification<Product> hasQuantity(Integer quantity) {
        return (root, query, criteriaBuilder) -> {
            if (quantity == null) {
                return null;
            }
            return criteriaBuilder.equal(
                    root.get("quantity"),
                    quantity
            );
        };
    }
}