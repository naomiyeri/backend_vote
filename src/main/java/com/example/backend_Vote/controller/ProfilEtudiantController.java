package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.ProfilEtudiantDto;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.ProfilEtudiantService;
import com.example.backend_Vote.service.SecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/profil-etudiant")
@CrossOrigin(origins = "http://localhost:4200")
public class ProfilEtudiantController {

    @Autowired
    private ProfilEtudiantService profilEtudiantService;

    @Autowired
    private SecurityService securityService;

    // Créer ou mettre à jour le profil étudiant
    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ProfilEtudiantDto> creerOuMettreAJourProfil(@Valid @RequestBody ProfilEtudiantDto profilDto) {
        Utilisateur utilisateur = securityService.getUtilisateurConnecte();
        
        ProfilEtudiantDto profilExistant = profilEtudiantService.obtenirProfilEtudiant(utilisateur.getId());
        
        ProfilEtudiantDto resultat;
        if (profilExistant == null) {
            resultat = profilEtudiantService.creerProfilEtudiant(utilisateur.getId(), profilDto);
        } else {
            resultat = profilEtudiantService.mettreAJourProfilEtudiant(utilisateur.getId(), profilDto);
        }
        
        return ResponseEntity.ok(resultat);
    }

    // Obtenir le profil étudiant de l'utilisateur connecté
    @GetMapping("/mon-profil")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<ProfilEtudiantDto> obtenirMonProfil() {
        Utilisateur utilisateur = securityService.getUtilisateurConnecte();
        ProfilEtudiantDto profil = profilEtudiantService.obtenirProfilEtudiant(utilisateur.getId());
        
        if (profil == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(profil);
    }

    // Vérifier si le profil est complet
    @GetMapping("/profil-complet")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Boolean> verifierProfilComplet() {
        Utilisateur utilisateur = securityService.getUtilisateurConnecte();
        boolean profilComplet = profilEtudiantService.aProfilComplet(utilisateur.getId());
        return ResponseEntity.ok(profilComplet);
    }

    // Obtenir tous les profils (admin seulement)
    @GetMapping("/tous")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProfilEtudiantDto>> obtenirTousLesProfils() {
        List<ProfilEtudiantDto> profils = profilEtudiantService.obtenirTousLesProfils();
        return ResponseEntity.ok(profils);
    }

    // Obtenir le profil d'un étudiant spécifique (admin seulement)
    @GetMapping("/{utilisateurId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProfilEtudiantDto> obtenirProfilEtudiant(@PathVariable Long utilisateurId) {
        ProfilEtudiantDto profil = profilEtudiantService.obtenirProfilEtudiant(utilisateurId);
        
        if (profil == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(profil);
    }
}



