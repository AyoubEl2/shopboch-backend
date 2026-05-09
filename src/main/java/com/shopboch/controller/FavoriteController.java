// src/main/java/com/shopboch/controller/FavoriteController.java
package com.shopboch.controller;

import com.shopboch.model.Favorite;
import com.shopboch.model.Product;
import com.shopboch.model.User;
import com.shopboch.repository.FavoriteRepository;
import com.shopboch.repository.ProductRepository;
import com.shopboch.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public FavoriteController(FavoriteRepository favoriteRepository,
                              UserRepository userRepository,
                              ProductRepository productRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    private User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("Utilisateur non connecté");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    // 📌 RÉCUPÉRER TOUS LES FAVORIS DE L'UTILISATEUR
    @GetMapping
    public ResponseEntity<?> getFavorites(HttpSession session) {
        try {
            User user = getCurrentUser(session);
            List<Favorite> favorites = favoriteRepository.findByUserOrderByCreatedAtDesc(user);
            List<Map<String, Object>> response = favorites.stream().map(fav -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", fav.getId());
                item.put("productId", fav.getProduct().getId());
                item.put("product", fav.getProduct());
                item.put("createdAt", fav.getCreatedAt());
                return item;
            }).collect(Collectors.toList());

            System.out.println("📋 Favoris chargés pour " + user.getEmail() + ": " + response.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 AJOUTER UN FAVORI
    @PostMapping("/add")
    public ResponseEntity<?> addFavorite(@RequestBody Map<String, Long> request, HttpSession session) {
        System.out.println("=========================================");
        System.out.println("❤️ AJOUT FAVORI");

        try {
            User user = getCurrentUser(session);
            Long productId = request.get("productId");

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

            // Vérifier si déjà en favori
            if (favoriteRepository.findByUserAndProduct(user, product).isPresent()) {
                return ResponseEntity.ok(Map.of("message", "Déjà dans les favoris", "alreadyExists", true));
            }

            Favorite favorite = new Favorite(user, product);
            Favorite saved = favoriteRepository.save(favorite);

            System.out.println("✅ Favori ajouté: " + product.getName() + " pour " + user.getEmail());
            System.out.println("=========================================");

            return ResponseEntity.ok(Map.of(
                    "message", "Produit ajouté aux favoris",
                    "favoriteId", saved.getId(),
                    "productId", productId
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 SUPPRIMER UN FAVORI
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long productId, HttpSession session) {
        System.out.println("=========================================");
        System.out.println("💔 SUPPRESSION FAVORI - ProductId: " + productId);

        try {
            User user = getCurrentUser(session);
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

            favoriteRepository.deleteByUserAndProduct(user, product);

            System.out.println("✅ Favori supprimé: " + product.getName() + " pour " + user.getEmail());
            System.out.println("=========================================");

            return ResponseEntity.ok(Map.of("message", "Produit retiré des favoris", "productId", productId));
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 VÉRIFIER SI UN PRODUIT EST EN FAVORI
    @GetMapping("/check/{productId}")
    public ResponseEntity<?> checkFavorite(@PathVariable Long productId, HttpSession session) {
        try {
            User user = getCurrentUser(session);
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

            boolean isFavorite = favoriteRepository.findByUserAndProduct(user, product).isPresent();

            return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}