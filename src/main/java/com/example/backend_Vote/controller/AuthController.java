package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.AuthResponse;
import com.example.backend_Vote.dto.LoginRequest;
import com.example.backend_Vote.dto.UtilisateurRegistrationDto;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.EmailService;
import com.example.backend_Vote.service.SecurityService;
import com.example.backend_Vote.service.UtilisateurService;
import com.example.backend_Vote.Component.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SecurityService securityService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UtilisateurRegistrationDto dto) {
        try {
            Utilisateur newUser = utilisateurService.registerUser(dto);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Inscription réussie. Veuillez vérifier votre email pour valider votre compte.",
                    "emailValide", false,
                    "utilisateur", Map.of(
                            "id", newUser.getId(),
                            "nom", newUser.getNom(),
                            "prenom", newUser.getPrenom(),
                            "email", newUser.getEmail(),
                            "role", newUser.getRole()
                    )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "error", "Erreur lors de l'inscription",
                            "details", e.getMessage(),
                            "type", e.getClass().getSimpleName()
                    ));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Vérifier si le compte est verrouillé
            if (securityService.estCompteVerrouille(loginRequest.getEmail())) {
                Long tempsRestant = securityService.getTempsRestantVerrouillage(loginRequest.getEmail());
                return ResponseEntity.status(HttpStatus.LOCKED)
                        .body(Map.of(
                                "error", "Compte temporairement verrouillé",
                                "tempsRestantMinutes", tempsRestant,
                                "message", "Trop de tentatives de connexion échouées. Réessayez dans " + tempsRestant + " minutes."
                        ));
            }

            // Vérifier si l'utilisateur peut tenter de se connecter
            if (!securityService.peutTenterConnexion(loginRequest.getEmail())) {
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body(Map.of(
                                "error", "Trop de tentatives de connexion",
                                "message", "Veuillez attendre avant de réessayer."
                        ));
            }

            // Vérifier si l'email est validé
            Utilisateur utilisateur = utilisateurService.getUserByEmail(loginRequest.getEmail())
                    .orElse(null);
            
            if (utilisateur != null && !utilisateur.getEmailValide()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "error", "Email non validé",
                                "message", "Votre email n'est pas encore validé. Veuillez vérifier votre boîte mail et cliquer sur le lien de validation."
                        ));
            }

            // Authentification
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails.getUsername(), userDetails.getAuthorities().iterator().next().getAuthority());

            // Réinitialiser les tentatives échouées en cas de succès
            securityService.reinitialiserTentatives(loginRequest.getEmail());

            return ResponseEntity.ok(new AuthResponse(token, userDetails.getUsername()));

        } catch (Exception e) {
            // Enregistrer la tentative échouée
            securityService.gererTentativeEchec(loginRequest.getEmail());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Erreur lors de la connexion",
                            "details", e.getMessage(),
                            "type", e.getClass().getSimpleName()
                    ));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getAuthStatus() {
        return ResponseEntity.ok(Map.of("status", "Service d'authentification opérationnel"));
    }

    @GetMapping("/")
    public ResponseEntity<String> authEndpoint() {
        return ResponseEntity.ok("Authentication endpoint is working");
    }

    @GetMapping("/validate")
    public ResponseEntity<String> validerEmail(@RequestParam String token) {
        System.out.println("=== CONTROLEUR VALIDATION ===");
        System.out.println("Token reçu dans le contrôleur: " + token);
        
        try {
            boolean validationReussie = utilisateurService.validerEmail(token);
            
            if (!validationReussie) {
                System.out.println("❌ Validation échouée dans le service");
                String errorHtml = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Erreur de Validation</title>
                        <meta charset="UTF-8">
                        <style>
                            body {
                                font-family: Arial, sans-serif;
                                text-align: center;
                                padding: 50px;
                                background-color: #f5f5f5;
                            }
                            .container {
                                background-color: white;
                                padding: 30px;
                                border-radius: 10px;
                                box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                                max-width: 500px;
                                margin: 0 auto;
                            }
                            .error {
                                color: #dc3545;
                                font-size: 24px;
                                margin-bottom: 20px;
                            }
                            .message {
                                color: #666;
                                margin-bottom: 30px;
                            }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <div class="error">❌ Erreur de Validation</div>
                            <div class="message">
                                Le lien de validation est invalide ou a expiré. Veuillez demander un nouveau lien de validation.
                            </div>
                        </div>
                    </body>
                    </html>
                    """;
                
                return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(errorHtml);
            }
            
            // Retourner une page HTML de confirmation
            String htmlResponse = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Email Validé</title>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            text-align: center;
                            padding: 50px;
                            background-color: #f5f5f5;
                        }
                        .container {
                            background-color: white;
                            padding: 30px;
                            border-radius: 10px;
                            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                            max-width: 500px;
                            margin: 0 auto;
                        }
                        .success {
                            color: #28a745;
                            font-size: 24px;
                            margin-bottom: 20px;
                        }
                        .message {
                            color: #666;
                            margin-bottom: 30px;
                        }
                        .button {
                            background-color: #007bff;
                            color: white;
                            padding: 12px 24px;
                            text-decoration: none;
                            border-radius: 5px;
                            display: inline-block;
                        }
                        .button:hover {
                            background-color: #0056b3;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="success">✅ Email Validé avec Succès !</div>
                        <div class="message">
                            Votre compte a été validé avec succès. Vous pouvez maintenant vous connecter à votre application.
                        </div>
                        <a href="http://localhost:3000/login" class="button">Se Connecter</a>
                    </div>
                </body>
                </html>
                """;
            
            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(htmlResponse);
                
        } catch (Exception e) {
            System.out.println("❌ Exception lors de la validation: " + e.getMessage());
            String errorHtml = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Erreur de Validation</title>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            text-align: center;
                            padding: 50px;
                            background-color: #f5f5f5;
                        }
                        .container {
                            background-color: white;
                            padding: 30px;
                            border-radius: 10px;
                            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
                            max-width: 500px;
                            margin: 0 auto;
                        }
                        .error {
                            color: #dc3545;
                            font-size: 24px;
                            margin-bottom: 20px;
                        }
                        .message {
                            color: #666;
                            margin-bottom: 30px;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="error">❌ Erreur de Validation</div>
                        <div class="message">
                            Une erreur s'est produite lors de la validation. Veuillez réessayer ou contacter l'administrateur.
                        </div>
                    </div>
                </body>
                </html>
                """;
            
            return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(errorHtml);
        }
    }

    // Endpoint pour renvoyer un email de validation
    @PostMapping("/resend-validation")
    public ResponseEntity<?> resendValidationEmail(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email requis"));
            }

            boolean emailSent = utilisateurService.renvoyerEmailValidation(email);
            
            if (emailSent) {
                return ResponseEntity.ok(Map.of(
                        "message", "Email de validation renvoyé avec succès. Veuillez vérifier votre boîte mail."
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Impossible de renvoyer l'email de validation",
                        "message", "Vérifiez que l'email est correct et que le compte n'est pas déjà validé."
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Erreur lors du renvoi de l'email",
                    "details", e.getMessage()
            ));
        }
    }
}