package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.ElectionDto;
import com.example.backend_Vote.dto.CreateElectionRequest;
import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.StatutElection;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.ElectionService;
import com.example.backend_Vote.service.SecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/elections")
@CrossOrigin(origins = "http://localhost:4200")
public class ElectionController {
    
    @Autowired
    private ElectionService electionService;
    
    @Autowired
    private SecurityService securityService;
    
    // Créer une nouvelle élection (admin seulement)
    @PostMapping
    public ResponseEntity<ElectionDto> createElection(
            @Valid @RequestBody CreateElectionRequest request,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        ElectionDto election = electionService.createElection(request, admin);
        return ResponseEntity.status(HttpStatus.CREATED).body(election);
    }
    
    // Obtenir toutes les élections
    @GetMapping
    public ResponseEntity<List<ElectionDto>> getAllElections() {
        List<ElectionDto> elections = electionService.getAllElections();
        return ResponseEntity.ok(elections);
    }
    
    // Obtenir toutes les élections avec informations d'éligibilité pour l'utilisateur connecté
    @GetMapping("/avec-eligibilite")
    public ResponseEntity<List<ElectionDto>> getAllElectionsWithEligibility(Authentication authentication) {
        Utilisateur utilisateur = securityService.getCurrentUser(authentication);
        List<ElectionDto> elections = electionService.getAllElectionsWithEligibility(utilisateur);
        return ResponseEntity.ok(elections);
    }
    
    // Obtenir une élection par ID
    @GetMapping("/{id}")
    public ResponseEntity<ElectionDto> getElectionById(@PathVariable Long id) {
        ElectionDto election = electionService.getElectionById(id);
        return ResponseEntity.ok(election);
    }
    
    // Obtenir une élection par ID avec informations d'éligibilité pour l'utilisateur connecté
    @GetMapping("/{id}/avec-eligibilite")
    public ResponseEntity<ElectionDto> getElectionByIdWithEligibility(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur utilisateur = securityService.getCurrentUser(authentication);
        ElectionDto election = electionService.getElectionByIdWithEligibility(id, utilisateur);
        return ResponseEntity.ok(election);
    }
    
    // Obtenir les élections en cours
    @GetMapping("/en-cours")
    public ResponseEntity<List<ElectionDto>> getElectionsEnCours() {
        List<ElectionDto> elections = electionService.getElectionsEnCours();
        return ResponseEntity.ok(elections);
    }
    
    // Obtenir les élections en cours avec informations d'éligibilité pour l'utilisateur connecté
    @GetMapping("/en-cours/avec-eligibilite")
    public ResponseEntity<List<ElectionDto>> getElectionsEnCoursWithEligibility(Authentication authentication) {
        Utilisateur utilisateur = securityService.getCurrentUser(authentication);
        List<ElectionDto> elections = electionService.getElectionsEnCoursWithEligibility(utilisateur);
        return ResponseEntity.ok(elections);
    }
    
    // Obtenir les élections où les candidatures sont ouvertes
    @GetMapping("/candidatures-ouvertes")
    public ResponseEntity<List<ElectionDto>> getElectionsCandidaturesOuvertes() {
        List<ElectionDto> elections = electionService.getElectionsCandidaturesOuvertes();
        return ResponseEntity.ok(elections);
    }
    
    // Vérifier l'éligibilité d'un utilisateur pour une élection
    @GetMapping("/{id}/eligibilite")
    public ResponseEntity<Boolean> verifierEligibilite(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur utilisateur = securityService.getCurrentUser(authentication);
        boolean eligible = electionService.estEligiblePourElection(id, utilisateur);
        return ResponseEntity.ok(eligible);
    }
    
    // Obtenir la raison de non-éligibilité
    @GetMapping("/{id}/raison-non-eligibilite")
    public ResponseEntity<String> obtenirRaisonNonEligibilite(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur utilisateur = securityService.getCurrentUser(authentication);
        String raison = electionService.getRaisonNonEligibilite(id, utilisateur);
        return ResponseEntity.ok(raison);
    }
    
    // Mettre à jour le statut d'une élection (admin seulement)
    @PutMapping("/{id}/statut")
    public ResponseEntity<ElectionDto> updateElectionStatus(
            @PathVariable Long id,
            @RequestParam StatutElection statut,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        ElectionDto election = electionService.updateElectionStatus(id, statut, admin);
        return ResponseEntity.ok(election);
    }
    
    // Supprimer une élection (admin seulement)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteElection(
            @PathVariable Long id,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        electionService.deleteElection(id, admin);
        return ResponseEntity.noContent().build();
    }
    
    // Obtenir les résultats d'une élection (admin seulement)
    @GetMapping("/{id}/resultats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getResultatsElection(@PathVariable Long id) {
        Map<String, Object> resultats = electionService.getResultatsElection(id);
        return ResponseEntity.ok(resultats);
    }
}





