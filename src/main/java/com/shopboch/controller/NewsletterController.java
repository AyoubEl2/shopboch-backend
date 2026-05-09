// src/main/java/com/shopboch/controller/NewsletterController.java
package com.shopboch.controller;

import com.shopboch.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/newsletter")
@CrossOrigin(origins = "http://localhost:5173")
public class NewsletterController {

    private final EmailService emailService;

    public NewsletterController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribeToNewsletter(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email requis"));
        }

        try {
            // Envoyer email avec code promo
            emailService.sendNewsletterPromoCode(email);

            System.out.println("✅ Newsletter - Email envoyé à: " + email);

            return ResponseEntity.ok(Map.of(
                    "message", "Inscription réussie ! Vérifiez vos emails pour votre code promo -20%"
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi email: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "Erreur lors de l'envoi de l'email"
            ));
        }
    }
}