// src/main/java/com/shopboch/repository/ProductRepository.java
package com.shopboch.repository;

import com.shopboch.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByGender(String gender);
    List<Product> findByCategory(String category);
    List<Product> findByBrandContainingIgnoreCase(String brand);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByDiscountIsNotNull();
}