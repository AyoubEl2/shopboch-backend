// src/main/java/com/shopboch/repository/CartRepository.java
package com.shopboch.repository;

import com.shopboch.model.Cart;
import com.shopboch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Récupérer le panier d'un utilisateur
    List<Cart> findByUser(User user);

    // Vérifier si un produit existe déjà dans le panier de l'utilisateur
    Optional<Cart> findByUserAndProductId(User user, Long productId);

    // Supprimer tous les articles du panier d'un utilisateur
    void deleteByUser(User user);
}