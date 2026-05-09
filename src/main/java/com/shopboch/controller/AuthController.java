// src/main/java/com/shopboch/controller/AuthController.java
package com.shopboch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.*;
import com.shopboch.model.User;
import com.shopboch.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/test")
    public ResponseEntity<?> test() {
        return ResponseEntity.ok(Map.of("message", "API fonctionne !"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest, HttpSession session) {
        String email = loginRequest.get("email");
        String password = loginRequest.get("password");

        System.out.println("=========================================");
        System.out.println("🔍 TENTATIVE DE CONNEXION");
        System.out.println("📧 Email: " + email);
        System.out.println("🔑 Mot de passe: " + password);
        System.out.println("=========================================");

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            System.out.println("❌ Email non trouvé dans la base de données");
            return ResponseEntity.badRequest().body(Map.of("error", "Email incorrect"));
        }

        User user = userOptional.get();
        System.out.println("✅ Utilisateur trouvé: " + user.getPrenom() + " " + user.getNom());
        System.out.println("📝 Mot de passe en BDD: " + user.getPassword());

        if (!user.getPassword().equals(password)) {
            System.out.println("❌ Mot de passe incorrect");
            return ResponseEntity.badRequest().body(Map.of("error", "Mot de passe incorrect"));
        }

        // Stocker l'utilisateur dans la session
        session.setAttribute("userId", user.getId());
        session.setAttribute("userEmail", user.getEmail());

        System.out.println("✅ CONNEXION RÉUSSIE !");
        System.out.println("🆔 User ID stocké: " + user.getId());
        System.out.println("📧 Email stocké: " + user.getEmail());
        System.out.println("🔑 Session ID: " + session.getId());
        System.out.println("=========================================");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Connexion réussie !");

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("nom", user.getNom());
        userData.put("prenom", user.getPrenom());
        userData.put("email", user.getEmail());
        userData.put("role", user.getRole());

        response.put("user", userData);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registerRequest) {
        String nom = registerRequest.get("nom");
        String prenom = registerRequest.get("prenom");
        String email = registerRequest.get("email");
        String password = registerRequest.get("password");
        String telephone = registerRequest.get("telephone");

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cet email est déjà utilisé"));
        }

        User user = new User(nom, prenom, email, password, telephone);
        User savedUser = userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Inscription réussie !");

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", savedUser.getId());
        userData.put("nom", savedUser.getNom());
        userData.put("prenom", savedUser.getPrenom());
        userData.put("email", savedUser.getEmail());
        userData.put("telephone", savedUser.getTelephone());
        userData.put("role", savedUser.getRole());

        response.put("user", userData);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        System.out.println("🚪 Déconnexion - Session ID: " + session.getId());
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}