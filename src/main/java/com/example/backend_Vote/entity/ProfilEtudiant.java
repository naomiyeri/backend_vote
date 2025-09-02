package com.example.backend_Vote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "profil_etudiant")
public class ProfilEtudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "matricule", unique = true, nullable = false)
    private String matricule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "filiere_id", nullable = false)
    private Filiere filiere;

    @Column(name = "annee_entree", nullable = false)
    private Integer anneeEntree;

    @Column(name = "promotion", nullable = false)
    private String promotion;

    @Column(name = "profil_complet", nullable = false)
    private Boolean profilComplete = false;

    // Constructeurs
    public ProfilEtudiant() {
    }

    public ProfilEtudiant(Long id, Utilisateur utilisateur, String matricule, Filiere filiere, 
                         Integer anneeEntree, String promotion, Boolean profilComplete) {
        this.id = id;
        this.utilisateur = utilisateur;
        this.matricule = matricule;
        this.filiere = filiere;
        this.anneeEntree = anneeEntree;
        this.promotion = promotion;
        this.profilComplete = profilComplete;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public void setFiliere(Filiere filiere) {
        this.filiere = filiere;
    }

    public Integer getAnneeEntree() {
        return anneeEntree;
    }

    public void setAnneeEntree(Integer anneeEntree) {
        this.anneeEntree = anneeEntree;
    }

    public String getPromotion() {
        return promotion;
    }

    public void setPromotion(String promotion) {
        this.promotion = promotion;
    }

    public Boolean getProfilComplete() {
        return profilComplete;
    }

    public void setProfilComplete(Boolean profilComplete) {
        this.profilComplete = profilComplete;
    }

    // Méthodes métier
    public boolean estProfilComplet() {
        return profilComplete != null && profilComplete;
    }

    public void marquerCommeComplet() {
        this.profilComplete = true;
    }

    public void marquerCommeIncomplet() {
        this.profilComplete = false;
    }

    // Méthode pour vérifier si le profil est valide
    public boolean estProfilValide() {
        return matricule != null && !matricule.trim().isEmpty() &&
               filiere != null &&
               anneeEntree != null &&
               promotion != null && !promotion.trim().isEmpty();
    }
}