// src/main/java/com/shopboch/model/Product.java
package com.shopboch.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "old_price")
    private BigDecimal oldPrice;

    private String discount;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private String brand;

    private String image;

    @Column(columnDefinition = "JSON")
    private String sizes;

    private Double rating;

    private Integer reviews;

    @Column(name = "stock")
    private Integer stock = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Product() {}

    public Product(String name, BigDecimal price, BigDecimal oldPrice, String discount,
                   String category, String gender, String brand, String image, String sizes, Integer stock) {
        this.name = name;
        this.price = price;
        this.oldPrice = oldPrice;
        this.discount = discount;
        this.category = category;
        this.gender = gender;
        this.brand = brand;
        this.image = image;
        this.sizes = sizes;
        this.stock = stock != null ? stock : 0;
        this.rating = 4.5;
        this.reviews = 0;
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getOldPrice() { return oldPrice; }
    public String getDiscount() { return discount; }
    public String getCategory() { return category; }
    public String getGender() { return gender; }
    public String getBrand() { return brand; }
    public String getImage() { return image; }
    public String getSizes() { return sizes; }
    public Double getRating() { return rating; }
    public Integer getReviews() { return reviews; }
    public Integer getStock() { return stock; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setOldPrice(BigDecimal oldPrice) { this.oldPrice = oldPrice; }
    public void setDiscount(String discount) { this.discount = discount; }
    public void setCategory(String category) { this.category = category; }
    public void setGender(String gender) { this.gender = gender; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setImage(String image) { this.image = image; }
    public void setSizes(String sizes) { this.sizes = sizes; }
    public void setRating(Double rating) { this.rating = rating; }
    public void setReviews(Integer reviews) { this.reviews = reviews; }
    public void setStock(Integer stock) { this.stock = stock; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}