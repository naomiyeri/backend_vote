package com.example.backend_Vote.controller;

import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.entity.Role;
import com.example.backend_Vote.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:4200")
public class TestController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/database")
    public ResponseEntity<?> testDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Connexion à la base de données réussie",
                    "database", connection.getMetaData().getDatabaseProductName(),
                    "version", connection.getMetaData().getDatabaseProductVersion()
            ));
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Erreur de connexion à la base de données",
                    "details", e.getMessage()
            ));
        }
    }







    @GetMapping("/create-user")
    public ResponseEntity<?> testCreateUser() {
        try {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setNom("Test");
            utilisateur.setPrenom("User");
            utilisateur.setEmail("test@example.com");
            utilisateur.setMotDePasse(passwordEncoder.encode("password123"));
            utilisateur.setRole(Role.ETUDIANT);
            utilisateur.setDateCreation(LocalDateTime.now());
            utilisateur.setActif(true);

            Utilisateur savedUser = utilisateurRepository.save(utilisateur);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Utilisateur créé avec succès",
                    "user", Map.of(
                            "id", savedUser.getId(),
                            "nom", savedUser.getNom(),
                            "email", savedUser.getEmail()
                    )
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Erreur lors de la création de l'utilisateur",
                    "details", e.getMessage(),
                    "type", e.getClass().getSimpleName()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "message", "Application opérationnelle",
                "timestamp", System.currentTimeMillis()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers() {
        try {
            var users = utilisateurRepository.findAll();
            var userList = users.stream().map(user -> Map.of(
                    "id", user.getId(),
                    "nom", user.getNom(),
                    "prenom", user.getPrenom(),
                    "email", user.getEmail(),
                    "role", user.getRole().name(),
                    "actif", user.getActif(),
                    "motDePasseHash", user.getMotDePasse().substring(0, Math.min(20, user.getMotDePasse().length())) + "..."
            )).toList();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "count", users.size(),
                    "users", userList
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Erreur lors de la récupération des utilisateurs",
                    "details", e.getMessage()
            ));
        }
    }

    @GetMapping("/test-password")
    public ResponseEntity<?> testPassword() {
        try {
            String testPassword = "MotDePasse123!";
            String encodedPassword = passwordEncoder.encode(testPassword);
            boolean matches = passwordEncoder.matches(testPassword, encodedPassword);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "testPassword", testPassword,
                    "encodedPassword", encodedPassword,
                    "matches", matches
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "Erreur lors du test de mot de passe",
                    "details", e.getMessage()
            ));
        }
    }
}
