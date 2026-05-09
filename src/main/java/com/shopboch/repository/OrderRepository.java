// src/main/java/com/shopboch/repository/OrderRepository.java
package com.shopboch.repository;

import com.shopboch.model.Order;
import com.shopboch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Trouver les commandes d'un utilisateur
    List<Order> findByUser(User user);

    // Trouver une commande par son numéro
    Optional<Order> findByOrderNumber(String orderNumber);

    // Trouver les commandes par statut
    List<Order> findByStatus(String status);
}