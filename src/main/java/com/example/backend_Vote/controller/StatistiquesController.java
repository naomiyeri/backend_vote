package com.example.backend_Vote.controller;

import com.example.backend_Vote.service.StatistiquesService;
import com.example.backend_Vote.service.SecurityService;
import com.example.backend_Vote.entity.Utilisateur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistiques")
@CrossOrigin(origins = "http://localhost:4200")
public class StatistiquesController {

    @Autowired
    private StatistiquesService statistiquesService;

    @Autowired
    private SecurityService securityService;

    // Obtenir les statistiques d'éligibilité pour une élection (admin seulement)
    @GetMapping("/election/{electionId}/eligibilite")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistiquesEligibilite(@PathVariable Long electionId) {
        Map<String, Object> statistiques = statistiquesService.getStatistiquesEligibilite(electionId);
        return ResponseEntity.ok(statistiques);
    }

    // Obtenir les statistiques globales du système (admin seulement)
    @GetMapping("/globales")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistiquesGlobales() {
        Map<String, Object> statistiques = statistiquesService.getStatistiquesGlobales();
        return ResponseEntity.ok(statistiques);
    }

    // Obtenir les statistiques par filière (admin seulement)
    @GetMapping("/par-filiere")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistiquesParFiliere() {
        Map<String, Object> statistiques = statistiquesService.getStatistiquesParFiliere();
        return ResponseEntity.ok(statistiques);
    }
}


