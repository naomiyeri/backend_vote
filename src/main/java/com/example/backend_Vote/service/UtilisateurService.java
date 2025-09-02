package com.example.backend_Vote.service;

import com.example.backend_Vote.dto.UtilisateurRegistrationDto;
import com.example.backend_Vote.entity.Role;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.exception.EmailAlreadyExistsException;
import com.example.backend_Vote.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UtilisateurService {
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityService securityService;

    private final EmailService emailService;

    @Autowired
    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder,
                              SecurityService securityService,
                              EmailService emailService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityService = securityService;
        this.emailService = emailService;
    }

    public Utilisateur save(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur registerUser(UtilisateurRegistrationDto dto) {
        // Vérifier si l'email existe déjà
        if (utilisateurRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException("Email déjà utilisé");
        }

        // Valider la complexité du mot de passe
        if (!securityService.validerMotDePasseComplexe(dto.getPassword())) {
            throw new IllegalArgumentException("Le mot de passe ne respecte pas les critères de sécurité");
        }

        // Créer le nouvel utilisateur
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(dto.getNom());
        utilisateur.setPrenom(dto.getPrenom());
        utilisateur.setEmail(dto.getEmail());
        utilisateur.setMotDePasse(passwordEncoder.encode(dto.getPassword()));
        utilisateur.setRole(dto.getRole() != null ? dto.getRole() : Role.ETUDIANT);
        utilisateur.setDateCreation(LocalDateTime.now());
        utilisateur.setActif(true);
        utilisateur.setEmailValide(false); // Email non validé par défaut

        // Générer un token de validation
        utilisateur.genererTokenValidation();

        // Sauvegarder l'utilisateur
        utilisateur = utilisateurRepository.save(utilisateur);

        // Envoyer l'email de validation
        try {
            emailService.sendValidationEmail(
                utilisateur.getEmail(), 
                utilisateur.getTokenValidation(), 
                utilisateur.getNom(), 
                utilisateur.getPrenom()
            );
            System.out.println("Email de validation envoyé avec succès à: " + utilisateur.getEmail());
        } catch (Exception e) {
            // Log l'erreur détaillée
            System.err.println("Erreur lors de l'envoi de l'email de validation: " + e.getMessage());
            e.printStackTrace();
            // Supprimer l'utilisateur si l'email ne peut pas être envoyé
            utilisateurRepository.delete(utilisateur);
            throw new RuntimeException("Impossible d'envoyer l'email de validation: " + e.getMessage());
        }

        return utilisateur;
    }

    public Optional<Utilisateur> getUserByEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }

    public Optional<Utilisateur> getUserById(Long id) {
        return utilisateurRepository.findById(id);
    }

    public List<Utilisateur> getAllUsers() {
        return utilisateurRepository.findAll();
    }

    public List<Utilisateur> getUsersByRole(Role role) {
        return utilisateurRepository.findByRole(role);
    }

    public Utilisateur updateUser(Long id, UtilisateurRegistrationDto dto) {
        return utilisateurRepository.findById(id)
                .map(utilisateur -> {
                    // Mettre à jour les champs modifiables
                    if (dto.getNom() != null) {
                        utilisateur.setNom(dto.getNom());
                    }
                    if (dto.getPrenom() != null) {
                        utilisateur.setPrenom(dto.getPrenom());
                    }
                    if (dto.getEmail() != null && !dto.getEmail().equals(utilisateur.getEmail())) {
                        // Vérifier que le nouvel email n'existe pas déjà
                        if (utilisateurRepository.existsByEmail(dto.getEmail())) {
                            throw new EmailAlreadyExistsException("Email déjà utilisé");
                        }
                        utilisateur.setEmail(dto.getEmail());
                    }
                    if (dto.getPassword() != null) {
                        // Valider la complexité du nouveau mot de passe
                        if (!securityService.validerMotDePasseComplexe(dto.getPassword())) {
                            throw new IllegalArgumentException("Le mot de passe ne respecte pas les critères de sécurité");
                        }
                        utilisateur.setMotDePasse(passwordEncoder.encode(dto.getPassword()));
                    }
                    if (dto.getRole() != null) {
                        utilisateur.setRole(dto.getRole());
                    }
                    
                    utilisateur.setDateModification(LocalDateTime.now());
                    return utilisateurRepository.save(utilisateur);
                })
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));
    }

    public void deleteUser(Long id) {
        utilisateurRepository.findById(id)
                .ifPresent(utilisateur -> {
                    utilisateur.setActif(false);
                    utilisateur.setDateModification(LocalDateTime.now());
                    utilisateurRepository.save(utilisateur);
                });
    }

    public void activateUser(Long id) {
        utilisateurRepository.findById(id)
                .ifPresent(utilisateur -> {
                    utilisateur.setActif(true);
                    utilisateur.setDateModification(LocalDateTime.now());
                    utilisateurRepository.save(utilisateur);
                });
    }

    public void deactivateUser(Long id) {
        utilisateurRepository.findById(id)
                .ifPresent(utilisateur -> {
                    utilisateur.setActif(false);
                    utilisateur.setDateModification(LocalDateTime.now());
                    utilisateurRepository.save(utilisateur);
                });
    }

    // Méthode pour valider l'email avec un token
    public boolean validerEmail(String token) {
        System.out.println("=== VALIDATION EMAIL ===");
        System.out.println("Token reçu: " + token);
        
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByTokenValidation(token);
        
        if (utilisateurOpt.isEmpty()) {
            System.out.println("❌ Aucun utilisateur trouvé avec ce token");
            return false;
        }
        
        Utilisateur utilisateur = utilisateurOpt.get();
        System.out.println("✅ Utilisateur trouvé: " + utilisateur.getEmail());
        System.out.println("Token en base: " + utilisateur.getTokenValidation());
        System.out.println("Email déjà validé: " + utilisateur.getEmailValide());
        System.out.println("Date expiration: " + utilisateur.getDateExpirationToken());
        
        if (!utilisateur.estTokenValidationValide()) {
            System.out.println("❌ Token expiré ou invalide");
            return false;
        }
        
        System.out.println("✅ Token valide, validation de l'email...");
        utilisateur.validerEmail();
        utilisateurRepository.save(utilisateur);
        System.out.println("✅ Email validé avec succès pour: " + utilisateur.getEmail());
        
        return true;
    }

    // Méthode pour renvoyer un email de validation
    public boolean renvoyerEmailValidation(String email) {
        return utilisateurRepository.findByEmail(email)
                .map(utilisateur -> {
                    if (!utilisateur.getEmailValide()) {
                        utilisateur.genererTokenValidation();
                        utilisateurRepository.save(utilisateur);
                        
                        try {
                            emailService.sendValidationEmail(
                                utilisateur.getEmail(), 
                                utilisateur.getTokenValidation(), 
                                utilisateur.getNom(), 
                                utilisateur.getPrenom()
                            );
                            return true;
                        } catch (Exception e) {
                            System.err.println("Erreur lors de l'envoi de l'email de validation: " + e.getMessage());
                            return false;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }
}
