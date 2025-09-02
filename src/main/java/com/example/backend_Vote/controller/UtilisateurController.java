package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.UtilisateurRegistrationDto;
import com.example.backend_Vote.entity.Role;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public ResponseEntity<List<Utilisateur>> getAllUsers() {
        List<Utilisateur> users = utilisateurService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/actifs")
    public ResponseEntity<List<Utilisateur>> getActiveUsers() {
        List<Utilisateur> users = utilisateurService.getUsersByRole(Role.ETUDIANT);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<Utilisateur>> getUsersByRole(@PathVariable Role role) {
        List<Utilisateur> users = utilisateurService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Utilisateur> getUserById(@PathVariable Long id) {
        return utilisateurService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UtilisateurRegistrationDto dto) {
        try {
            Utilisateur newUser = utilisateurService.registerUser(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Utilisateur créé avec succès",
                            "utilisateur", Map.of(
                                    "id", newUser.getId(),
                                    "nom", newUser.getNom(),
                                    "prenom", newUser.getPrenom(),
                                    "email", newUser.getEmail(),
                                    "role", newUser.getRole().name()
                            )
                    ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UtilisateurRegistrationDto dto) {
        try {
            Utilisateur updatedUser = utilisateurService.updateUser(id, dto);
            return ResponseEntity.ok(Map.of(
                    "message", "Utilisateur mis à jour avec succès",
                    "utilisateur", Map.of(
                            "id", updatedUser.getId(),
                            "nom", updatedUser.getNom(),
                            "prenom", updatedUser.getPrenom(),
                            "email", updatedUser.getEmail(),
                            "role", updatedUser.getRole().name()
                    )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            utilisateurService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<?> activateUser(@PathVariable Long id) {
        try {
            utilisateurService.activateUser(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur activé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        try {
            utilisateurService.deactivateUser(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur désactivé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
