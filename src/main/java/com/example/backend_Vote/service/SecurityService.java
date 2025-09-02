package com.example.backend_Vote.service;

import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SecurityService {

    private final UtilisateurRepository utilisateurRepository;
    
    // Configuration de sécurité
    private static final int MAX_TENTATIVES = 5;
    private static final int DUREE_VERROUILLAGE_MINUTES = 15;

    @Autowired
    public SecurityService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Vérifie si un utilisateur peut tenter de se connecter
     */
    public boolean peutTenterConnexion(String email) {
        return utilisateurRepository.findByEmail(email)
                .map(utilisateur -> !utilisateur.estCompteVerrouille())
                .orElse(true); // Si l'utilisateur n'existe pas, on permet la tentative
    }

    /**
     * Gère une tentative de connexion échouée
     */
    public void gererTentativeEchec(String email) {
        utilisateurRepository.findByEmail(email).ifPresent(utilisateur -> {
            utilisateur.incrementerTentativesEchec();
            
            // Vérifier si le compte doit être verrouillé
            if (utilisateur.getTentativesEchec() >= MAX_TENTATIVES) {
                utilisateur.verrouillerCompte(DUREE_VERROUILLAGE_MINUTES);
            }
            
            utilisateurRepository.save(utilisateur);
        });
    }

    /**
     * Réinitialise les tentatives d'échec après une connexion réussie
     */
    public void reinitialiserTentatives(String email) {
        utilisateurRepository.findByEmail(email).ifPresent(utilisateur -> {
            utilisateur.reinitialiserTentativesEchec();
            utilisateurRepository.save(utilisateur);
        });
    }

    /**
     * Valide la complexité d'un mot de passe
     */
    public boolean validerMotDePasseComplexe(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8) {
            return false;
        }

        boolean aMinuscule = motDePasse.matches(".*[a-z].*");
        boolean aMajuscule = motDePasse.matches(".*[A-Z].*");
        boolean aChiffre = motDePasse.matches(".*\\d.*");
        boolean aCaractereSpecial = motDePasse.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");

        return aMinuscule && aMajuscule && aChiffre && aCaractereSpecial;
    }

    /**
     * Vérifie si un compte est verrouillé
     */
    public boolean estCompteVerrouille(String email) {
        return utilisateurRepository.findByEmail(email)
                .map(Utilisateur::estCompteVerrouille)
                .orElse(false);
    }

    /**
     * Obtient le temps restant avant déverrouillage automatique
     */
    public Long getTempsRestantVerrouillage(String email) {
        return utilisateurRepository.findByEmail(email)
                .map(utilisateur -> {
                    if (utilisateur.getVerrouillageJusqua() != null) {
                        long tempsRestant = java.time.Duration.between(
                                LocalDateTime.now(), 
                                utilisateur.getVerrouillageJusqua()
                        ).toMinutes();
                        return Math.max(0, tempsRestant);
                    }
                    return 0L;
                })
                .orElse(0L);
    }

    /**
     * Obtient l'utilisateur actuellement connecté
     */
    public Utilisateur getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Aucun utilisateur authentifié");
        }
        
        String email = authentication.getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + email));
    }

    /**
     * Obtient l'utilisateur actuellement connecté depuis le contexte de sécurité
     */
    public Utilisateur getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return getCurrentUser(authentication);
    }

    /**
     * Obtient l'utilisateur actuellement connecté (alias pour compatibilité)
     */
    public Utilisateur getUtilisateurConnecte() {
        return getCurrentUser();
    }
}
