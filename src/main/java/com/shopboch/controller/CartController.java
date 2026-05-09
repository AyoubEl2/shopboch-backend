// src/main/java/com/shopboch/controller/CartController.java
package com.shopboch.controller;

import com.shopboch.model.Cart;
import com.shopboch.model.Product;
import com.shopboch.model.User;
import com.shopboch.repository.CartRepository;
import com.shopboch.repository.ProductRepository;
import com.shopboch.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class CartController {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartController(CartRepository cartRepository,
                          UserRepository userRepository,
                          ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    private User getCurrentUser(HttpSession session) {
        System.out.println("=========================================");
        System.out.println("🔍 getCurrentUser - Session ID: " + session.getId());

        Long userId = (Long) session.getAttribute("userId");
        System.out.println("🔍 userId dans session: " + userId);

        if (userId == null) {
            System.out.println("❌ Aucun utilisateur trouvé dans la session !");
            System.out.println("📋 Attributs de session: ");
            java.util.Enumeration<String> names = session.getAttributeNames();
            while (names.hasMoreElements()) {
                String name = names.nextElement();
                System.out.println("   - " + name + " = " + session.getAttribute(name));
            }
            throw new RuntimeException("Utilisateur non connecté");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        System.out.println("✅ Utilisateur trouvé: " + user.getPrenom() + " " + user.getNom());
        System.out.println("=========================================");
        return user;
    }

    @GetMapping
    public ResponseEntity<?> getCart(HttpSession session) {
        try {
            User user = getCurrentUser(session);
            List<Cart> cart = cartRepository.findByUser(user);
            System.out.println("📦 Panier récupéré: " + cart.size() + " articles");
            return ResponseEntity.ok(cart);
        } catch (Exception e) {
            System.out.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> request, HttpSession session) {
        System.out.println("=========================================");
        System.out.println("🛒 AJOUT AU PANIER");
        System.out.println("ProductId: " + request.get("productId"));
        System.out.println("Quantité: " + request.get("quantity"));
        System.out.println("Session ID: " + session.getId());
        System.out.println("=========================================");

        try {
            User user = getCurrentUser(session);
            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = request.get("quantity") != null ? (Integer) request.get("quantity") : 1;
            String size = (String) request.get("size");

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

            Optional<Cart> existingCart = cartRepository.findByUserAndProductId(user, productId);

            if (existingCart.isPresent()) {
                Cart cart = existingCart.get();
                cart.setQuantity(cart.getQuantity() + quantity);
                cartRepository.save(cart);
                System.out.println("✅ Quantité mise à jour pour: " + product.getName());
            } else {
                Cart cart = new Cart(user, product, quantity, size);
                cartRepository.save(cart);
                System.out.println("✅ Nouveau produit ajouté: " + product.getName());
            }

            return ResponseEntity.ok(Map.of("message", "Produit ajouté au panier"));
        } catch (Exception e) {
            System.out.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/update/{cartId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long cartId, @RequestBody Map<String, Integer> request, HttpSession session) {
        try {
            User user = getCurrentUser(session);
            Integer quantity = request.get("quantity");

            Cart cart = cartRepository.findById(cartId)
                    .orElseThrow(() -> new RuntimeException("Article non trouvé"));

            if (!cart.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé"));
            }

            cart.setQuantity(quantity);
            cartRepository.save(cart);
            System.out.println("✅ Quantité mise à jour: " + cart.getProduct().getName() + " x" + quantity);
            return ResponseEntity.ok(Map.of("message", "Quantité mise à jour"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/remove/{cartId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long cartId, HttpSession session) {
        try {
            User user = getCurrentUser(session);
            Cart cart = cartRepository.findById(cartId)
                    .orElseThrow(() -> new RuntimeException("Article non trouvé"));

            if (!cart.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé"));
            }

            String productName = cart.getProduct().getName();
            cartRepository.deleteById(cartId);
            System.out.println("🗑️ Produit retiré du panier: " + productName);
            return ResponseEntity.ok(Map.of("message", "Produit retiré du panier"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(HttpSession session) {
        try {
            User user = getCurrentUser(session);
            cartRepository.deleteByUser(user);
            System.out.println("🗑️ Panier vidé pour l'utilisateur: " + user.getEmail());
            return ResponseEntity.ok(Map.of("message", "Panier vidé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}