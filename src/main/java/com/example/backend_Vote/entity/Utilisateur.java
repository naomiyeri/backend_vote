package com.example.backend_Vote.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur")
@EntityListeners(AuditingEntityListener.class)
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "prenom", nullable = false)
    private String prenom;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @JsonIgnore
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role = Role.ETUDIANT; // Rôle par défaut

    // Relation avec le profil étudiant (pour les étudiants uniquement)
    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ProfilEtudiant profilEtudiant;

    // Champs de sécurité pour protection contre les attaques par force brute
    @Column(name = "compte_verrouille")
    private Boolean compteVerrouille = false;

    @Column(name = "tentatives_echec")
    private Integer tentativesEchec = 0;

    @Column(name = "derniere_tentative")
    private LocalDateTime derniereTentative;

    @Column(name = "verrouillage_jusqua")
    private LocalDateTime verrouillageJusqua;

    // Champs d'audit
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "actif")
    private Boolean actif = true;

    // Champs pour validation par email
    @Column(name = "email_valide")
    private Boolean emailValide = false;

    @Column(name = "token_validation")
    private String tokenValidation;

    @Column(name = "date_expiration_token")
    private LocalDateTime dateExpirationToken;

    // Méthodes pour la gestion de la sécurité
    public void incrementerTentativesEchec() {
        this.tentativesEchec++;
        this.derniereTentative = LocalDateTime.now();
    }

    public void reinitialiserTentativesEchec() {
        this.tentativesEchec = 0;
        this.derniereTentative = null;
        this.compteVerrouille = false;
        this.verrouillageJusqua = null;
    }

    public void verrouillerCompte(int minutes) {
        this.compteVerrouille = true;
        this.verrouillageJusqua = LocalDateTime.now().plusMinutes(minutes);
    }

    public boolean estCompteVerrouille() {
        if (this.compteVerrouille && this.verrouillageJusqua != null) {
            if (LocalDateTime.now().isAfter(this.verrouillageJusqua)) {
                // Déverrouiller automatiquement après expiration
                this.compteVerrouille = false;
                this.verrouillageJusqua = null;
                return false;
            }
            return true;
        }
        return false;
    }

    // Accesseurs cohérents pour utilisation par Spring Security
    public String getPassword() {
        return motDePasse;
    }

    public void setPassword(String password) {
        this.motDePasse = password;
    }

    public String getUsername() {
        return email;
    }

    public boolean isEnabled() {
        return actif && !estCompteVerrouille();
    }

    public boolean isAccountNonLocked() {
        return !estCompteVerrouille();
    }

    public boolean isAccountNonExpired() {
        return actif;
    }

    public boolean isCredentialsNonExpired() {
        return actif;
    }

    // Getters et Setters manuels
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public ProfilEtudiant getProfilEtudiant() {
        return profilEtudiant;
    }

    public void setProfilEtudiant(ProfilEtudiant profilEtudiant) {
        this.profilEtudiant = profilEtudiant;
    }

    public Boolean getCompteVerrouille() {
        return compteVerrouille;
    }

    public void setCompteVerrouille(Boolean compteVerrouille) {
        this.compteVerrouille = compteVerrouille;
    }

    public Integer getTentativesEchec() {
        return tentativesEchec;
    }

    public void setTentativesEchec(Integer tentativesEchec) {
        this.tentativesEchec = tentativesEchec;
    }

    public LocalDateTime getDerniereTentative() {
        return derniereTentative;
    }

    public void setDerniereTentative(LocalDateTime derniereTentative) {
        this.derniereTentative = derniereTentative;
    }

    public LocalDateTime getVerrouillageJusqua() {
        return verrouillageJusqua;
    }

    public void setVerrouillageJusqua(LocalDateTime verrouillageJusqua) {
        this.verrouillageJusqua = verrouillageJusqua;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    // Getters et Setters pour validation par email
    public Boolean getEmailValide() {
        return emailValide;
    }

    public void setEmailValide(Boolean emailValide) {
        this.emailValide = emailValide;
    }

    public String getTokenValidation() {
        return tokenValidation;
    }

    public void setTokenValidation(String tokenValidation) {
        this.tokenValidation = tokenValidation;
    }

    public LocalDateTime getDateExpirationToken() {
        return dateExpirationToken;
    }

    public void setDateExpirationToken(LocalDateTime dateExpirationToken) {
        this.dateExpirationToken = dateExpirationToken;
    }

    // Méthodes pour la validation par email
    public void genererTokenValidation() {
        this.tokenValidation = java.util.UUID.randomUUID().toString();
        this.dateExpirationToken = LocalDateTime.now().plusHours(24); // Token valide 24h
    }

    public boolean estTokenValidationValide() {
        return this.tokenValidation != null && 
               this.dateExpirationToken != null && 
               LocalDateTime.now().isBefore(this.dateExpirationToken);
    }

    public void validerEmail() {
        this.emailValide = true;
        this.tokenValidation = null;
        this.dateExpirationToken = null;
    }
}
