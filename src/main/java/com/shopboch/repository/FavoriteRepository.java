// src/main/java/com/shopboch/repository/FavoriteRepository.java
package com.shopboch.repository;

import com.shopboch.model.Favorite;
import com.shopboch.model.User;
import com.shopboch.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUser(User user);

    List<Favorite> findByUserOrderByCreatedAtDesc(User user);

    Optional<Favorite> findByUserAndProduct(User user, Product product);

    void deleteByUserAndProduct(User user, Product product);

    long countByUser(User user);
}