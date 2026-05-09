// src/main/java/com/shopboch/controller/ProductController.java
package com.shopboch.controller;

import com.shopboch.model.Product;
import com.shopboch.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/gender/{gender}")
    public List<Product> getProductsByGender(@PathVariable String gender) {
        return productRepository.findByGender(gender);
    }

    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable String category) {
        return productRepository.findByCategory(category);
    }

    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String q) {
        return productRepository.findByNameContainingIgnoreCase(q);
    }

    @GetMapping("/promos")
    public List<Product> getPromoProducts() {
        return productRepository.findByDiscountIsNotNull();
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        product.setCreatedAt(java.time.LocalDateTime.now());
        return productRepository.save(product);
    }

    // ✅ MODIFIER UN PRODUIT - CORRIGÉ
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(productDetails.getName());
                    product.setPrice(productDetails.getPrice());
                    product.setOldPrice(productDetails.getOldPrice());
                    product.setDiscount(productDetails.getDiscount());
                    product.setCategory(productDetails.getCategory());
                    product.setGender(productDetails.getGender());
                    product.setBrand(productDetails.getBrand());
                    product.setImage(productDetails.getImage());
                    product.setSizes(productDetails.getSizes());
                    product.setStock(productDetails.getStock());
                    return ResponseEntity.ok(productRepository.save(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    productRepository.delete(product);
                    return ResponseEntity.ok(Map.of("message", "Produit supprimé"));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}