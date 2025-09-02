package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.CandidatureDto;
import com.example.backend_Vote.dto.CandidatureRequest;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.CandidatureService;
import com.example.backend_Vote.service.SecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
@CrossOrigin(origins = "http://localhost:4200")
public class CandidatureController {
    
    @Autowired
    private CandidatureService candidatureService;
    
    @Autowired
    private SecurityService securityService;
    
    // Soumettre une candidature
    @PostMapping
    public ResponseEntity<CandidatureDto> submitCandidature(
            @Valid @RequestBody CandidatureRequest request,
            Authentication authentication) {
        Utilisateur candidat = securityService.getCurrentUser(authentication);
        CandidatureDto candidature = candidatureService.submitCandidature(request, candidat);
        return ResponseEntity.status(HttpStatus.CREATED).body(candidature);
    }
    
    // Obtenir toutes les candidatures d'une élection
    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<CandidatureDto>> getCandidaturesByElection(@PathVariable Long electionId) {
        List<CandidatureDto> candidatures = candidatureService.getCandidaturesByElection(electionId);
        return ResponseEntity.ok(candidatures);
    }
    
    // Obtenir les candidatures validées d'une élection
    @GetMapping("/election/{electionId}/validees")
    public ResponseEntity<List<CandidatureDto>> getCandidaturesValideesByElection(@PathVariable Long electionId) {
        List<CandidatureDto> candidatures = candidatureService.getCandidaturesValideesByElection(electionId);
        return ResponseEntity.ok(candidatures);
    }
    
    // Obtenir les candidatures en attente (admin seulement)
    @GetMapping("/en-attente")
    public ResponseEntity<List<CandidatureDto>> getCandidaturesEnAttente(Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        List<CandidatureDto> candidatures = candidatureService.getCandidaturesEnAttente();
        return ResponseEntity.ok(candidatures);
    }
    
    // Valider une candidature (admin seulement)
    @PutMapping("/{id}/valider")
    public ResponseEntity<CandidatureDto> validateCandidature(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        CandidatureDto candidature = candidatureService.validateCandidature(id, admin);
        return ResponseEntity.ok(candidature);
    }
    
    // Rejeter une candidature (admin seulement)
    @PutMapping("/{id}/rejeter")
    public ResponseEntity<CandidatureDto> rejectCandidature(
            @PathVariable Long id,
            @RequestParam String motifRejet,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        CandidatureDto candidature = candidatureService.rejectCandidature(id, motifRejet, admin);
        return ResponseEntity.ok(candidature);
    }
    
    // Obtenir les candidatures d'un utilisateur
    @GetMapping("/utilisateur/{userId}")
    public ResponseEntity<List<CandidatureDto>> getCandidaturesByUser(
            @PathVariable Long userId,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        List<CandidatureDto> candidatures = candidatureService.getCandidaturesByUser(userId);
        return ResponseEntity.ok(candidatures);
    }
    
    // Supprimer une candidature
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidature(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        candidatureService.deleteCandidature(id, user);
        return ResponseEntity.noContent().build();
    }
}







