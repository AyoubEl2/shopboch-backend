// src/main/java/com/shopboch/controller/OrderController.java
package com.shopboch.controller;

import com.shopboch.model.Cart;
import com.shopboch.model.Order;
import com.shopboch.model.User;
import com.shopboch.repository.CartRepository;
import com.shopboch.repository.OrderRepository;
import com.shopboch.repository.UserRepository;
import com.shopboch.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public OrderController(OrderRepository orderRepository,
                           CartRepository cartRepository,
                           UserRepository userRepository,
                           EmailService emailService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    private User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("Utilisateur non connecté");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    // 📌 CRÉER UNE COMMANDE
    @PostMapping("/create")
    @Transactional
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> orderRequest, HttpSession session) {
        try {
            User user = getCurrentUser(session);
            List<Cart> cartItems = cartRepository.findByUser(user);

            System.out.println("📦 Panier trouvé: " + cartItems.size() + " articles");

            if (cartItems.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Panier vide"));
            }

            BigDecimal total = cartItems.stream()
                    .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("💰 Total calculé: " + total + "€");

            String orderNumber = "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

            System.out.println("📄 Numéro de commande: " + orderNumber);

            StringBuilder itemsBuilder = new StringBuilder("[");
            for (int i = 0; i < cartItems.size(); i++) {
                Cart item = cartItems.get(i);
                itemsBuilder.append("{")
                        .append("\"productId\":").append(item.getProduct().getId()).append(",")
                        .append("\"name\":\"").append(item.getProduct().getName()).append("\",")
                        .append("\"price\":").append(item.getProduct().getPrice()).append(",")
                        .append("\"quantity\":").append(item.getQuantity()).append(",")
                        .append("\"size\":\"").append(item.getSize() != null ? item.getSize() : "").append("\"")
                        .append("}");
                if (i < cartItems.size() - 1) itemsBuilder.append(",");
            }
            itemsBuilder.append("]");

            Order order = new Order();
            order.setUser(user);
            order.setOrderNumber(orderNumber);
            order.setCustomerName(user.getPrenom() + " " + user.getNom());
            order.setCustomerEmail(user.getEmail());
            order.setCustomerPhone(user.getTelephone());
            order.setShippingAddress((String) orderRequest.getOrDefault("shippingAddress", "Adresse non fournie"));
            order.setTotal(total);
            order.setStatus("En attente");
            order.setPaymentMethod((String) orderRequest.getOrDefault("paymentMethod", "card"));
            order.setPaymentStatus("En attente");
            order.setItems(itemsBuilder.toString());
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            Order savedOrder = orderRepository.save(order);
            System.out.println("✅ Commande sauvegardée avec ID: " + savedOrder.getId());

            cartRepository.deleteByUser(user);
            System.out.println("🗑️ Panier vidé");

            try {
                if (emailService != null) {
                    emailService.sendOrderConfirmation(user.getEmail(), user.getPrenom(), orderNumber, total.doubleValue());
                    System.out.println("📧 Email de confirmation envoyé");
                }
            } catch (Exception e) {
                System.out.println("❌ Erreur envoi email: " + e.getMessage());
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Commande créée avec succès !");
            response.put("orderNumber", orderNumber);
            response.put("orderId", savedOrder.getId());
            response.put("total", total);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 RÉCUPÉRER MES COMMANDES (utilisateur connecté)
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(HttpSession session) {
        try {
            User user = getCurrentUser(session);
            List<Order> orders = orderRepository.findByUser(user);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 RÉCUPÉRER UNE COMMANDE PAR NUMÉRO
    @GetMapping("/{orderNumber}")
    public ResponseEntity<?> getOrderByNumber(@PathVariable String orderNumber, HttpSession session) {
        try {
            User user = getCurrentUser(session);
            Order order = orderRepository.findByOrderNumber(orderNumber)
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

            if (!order.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé"));
            }

            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 📌 RÉCUPÉRER TOUTES LES COMMANDES (pour admin)
    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders(HttpSession session) {
        try {
            User user = getCurrentUser(session);
            if (!"ADMIN".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé. Rôle requis: ADMIN"));
            }
            List<Order> allOrders = orderRepository.findAll();
            System.out.println("📋 Nombre de commandes trouvées: " + allOrders.size());
            return ResponseEntity.ok(allOrders);
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ METTRE À JOUR LE STATUT D'UNE COMMANDE (pour admin)
    @PutMapping("/{orderId}/status")
    @Transactional
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @RequestBody Map<String, String> request, HttpSession session) {
        try {
            User user = getCurrentUser(session);

            System.out.println("🔍 Mise à jour statut - Admin: " + user.getEmail());
            System.out.println("📦 Order ID: " + orderId);
            System.out.println("📝 Nouveau statut reçu: " + request.get("status"));

            if (!"ADMIN".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé"));
            }

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée avec ID: " + orderId));

            String newStatus = request.get("status");
            if (newStatus == null || newStatus.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Le statut est requis"));
            }

            order.setStatus(newStatus);
            order.setUpdatedAt(LocalDateTime.now());

            Order savedOrder = orderRepository.save(order);
            System.out.println("✅ Statut mis à jour avec succès: " + savedOrder.getStatus());

            return ResponseEntity.ok(Map.of(
                    "message", "Statut mis à jour avec succès",
                    "status", savedOrder.getStatus(),
                    "orderId", savedOrder.getId()
            ));

        } catch (Exception e) {
            System.err.println("❌ Erreur détaillée: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Erreur interne: " + e.getMessage()));
        }
    }

    // ✅ SUPPRIMER UNE COMMANDE (pour admin)
    @DeleteMapping("/{orderId}")
    @Transactional
    public ResponseEntity<?> deleteOrder(@PathVariable Long orderId, HttpSession session) {
        try {
            User user = getCurrentUser(session);

            if (!"ADMIN".equals(user.getRole())) {
                return ResponseEntity.status(403).body(Map.of("error", "Accès non autorisé"));
            }

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée avec ID: " + orderId));

            orderRepository.delete(order);
            System.out.println("🗑️ Commande supprimée avec ID: " + orderId);

            return ResponseEntity.ok(Map.of(
                    "message", "Commande supprimée avec succès",
                    "orderId", orderId
            ));

        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Erreur interne: " + e.getMessage()));
        }
    }
}