package com.example.backend_Vote.controller;

import com.example.backend_Vote.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/email-test")
@CrossOrigin(origins = "http://localhost:4200")
public class EmailTestController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/test")
    public ResponseEntity<?> testerEmail(@RequestParam String email) {
        try {
            emailService.sendValidationEmail(
                email, 
                "test-token-123", 
                "Test", 
                "User"
            );
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Email de test envoyé avec succès !"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", "Erreur lors de l'envoi",
                "details", e.getMessage(),
                "stackTrace", e.getStackTrace().toString()
            ));
        }
    }

    @GetMapping("/config")
    public ResponseEntity<?> getEmailConfig() {
        try {
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "mailUsername", System.getenv("MAIL_USERNAME"),
                "mailPassword", System.getenv("MAIL_PASSWORD") != null ? "***CONFIGURÉ***" : "NON CONFIGURÉ",
                "message", "Configuration email récupérée"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", "Erreur lors de la récupération de la configuration",
                "details", e.getMessage()
            ));
        }
    }
}

