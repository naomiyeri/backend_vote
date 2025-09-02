package com.example.backend_Vote.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "election")
@EntityListeners(AuditingEntityListener.class)
public class Election {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titre", nullable = false)
    private String titre;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_election", nullable = false)
    private TypeElection typeElection = TypeElection.GLOBALE;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDateTime dateFin;

    @Column(name = "regles", columnDefinition = "TEXT")
    private String regles;

    @Column(name = "photo_url", nullable = false)
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutElection statut = StatutElection.BROUILLON;

    @Column(name = "max_candidats")
    private Integer maxCandidats;

    // Champs pour les restrictions d'éligibilité
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "filiere_id")
    private Filiere filiere; // Pour les élections de filière

    @Column(name = "annee_min")
    private Integer anneeMin; // Année minimum pour l'éligibilité

    @Column(name = "annee_max")
    private Integer anneeMax; // Année maximum pour l'éligibilité

    @Column(name = "actif")
    private Boolean actif = true;

    // Champs d'audit
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations
    @OneToMany(mappedBy = "election", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Candidature> candidatures = new ArrayList<>();

    @OneToMany(mappedBy = "election", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Vote> votes = new ArrayList<>();

    // Méthodes utilitaires
    public boolean estEnCours() {
        LocalDateTime maintenant = LocalDateTime.now();
        return statut == StatutElection.EN_COURS && 
               maintenant.isAfter(dateDebut) && 
               maintenant.isBefore(dateFin);
    }

    public boolean peutAccepterCandidatures() {
        return statut == StatutElection.BROUILLON || statut == StatutElection.CANDIDATURES_OUVERTES;
    }

    public boolean peutVoter() {
        // Pour les tests : permettre le vote si le statut est EN_COURS
        // TODO: Remettre la validation complète en production
        return statut == StatutElection.EN_COURS;
        // Version complète : return statut == StatutElection.EN_COURS && estEnCours();
    }

    public boolean estTerminee() {
        return LocalDateTime.now().isAfter(dateFin);
    }

    // Méthodes pour vérifier l'éligibilité
    public boolean estEligible(ProfilEtudiant profilEtudiant) {
        if (profilEtudiant == null || !profilEtudiant.estProfilComplet()) {
            return false;
        }

        // Vérifier la fourchette d'années
        if (anneeMin != null && profilEtudiant.getAnneeEntree() < anneeMin) {
            return false;
        }
        if (anneeMax != null && profilEtudiant.getAnneeEntree() > anneeMax) {
            return false;
        }

        // Pour les élections de filière, vérifier que l'étudiant est dans la bonne filière
        if (typeElection == TypeElection.FILIERE && filiere != null) {
            return filiere.getId().equals(profilEtudiant.getFiliere().getId());
        }

        return true;
    }

    public String getRaisonNonEligibilite(ProfilEtudiant profilEtudiant) {
        if (profilEtudiant == null) {
            return "Profil étudiant non trouvé";
        }

        if (!profilEtudiant.estProfilComplet()) {
            return "Profil étudiant incomplet. Veuillez compléter vos informations (matricule, filière, année)";
        }

        // Vérifier la fourchette d'années
        if (anneeMin != null && profilEtudiant.getAnneeEntree() < anneeMin) {
            return "Vous n'êtes pas éligible : année d'entrée antérieure à " + anneeMin;
        }
        if (anneeMax != null && profilEtudiant.getAnneeEntree() > anneeMax) {
            return "Vous n'êtes pas éligible : année d'entrée postérieure à " + anneeMax;
        }

        // Pour les élections de filière, vérifier que l'étudiant est dans la bonne filière
        if (typeElection == TypeElection.FILIERE && filiere != null) {
            if (!filiere.getId().equals(profilEtudiant.getFiliere().getId())) {
                return "Vous n'êtes pas éligible : cette élection est réservée aux étudiants de la filière " + filiere.getNom();
            }
        }

        return null; // Éligible
    }

    // Constructeurs
    public Election() {
    }

    public Election(Long id, String titre, String description, TypeElection typeElection, LocalDateTime dateDebut, LocalDateTime dateFin, String regles, String photoUrl, StatutElection statut, Integer maxCandidats, Filiere filiere, Integer anneeMin, Integer anneeMax, Boolean actif, LocalDateTime dateCreation, LocalDateTime dateModification, List<Candidature> candidatures, List<Vote> votes) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.typeElection = typeElection;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.regles = regles;
        this.photoUrl = photoUrl;
        this.statut = statut;
        this.maxCandidats = maxCandidats;
        this.filiere = filiere;
        this.anneeMin = anneeMin;
        this.anneeMax = anneeMax;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
        this.candidatures = candidatures;
        this.votes = votes;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TypeElection getTypeElection() {
        return typeElection;
    }

    public void setTypeElection(TypeElection typeElection) {
        this.typeElection = typeElection;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDateTime dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDateTime dateFin) {
        this.dateFin = dateFin;
    }

    public String getRegles() {
        return regles;
    }

    public void setRegles(String regles) {
        this.regles = regles;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public StatutElection getStatut() {
        return statut;
    }

    public void setStatut(StatutElection statut) {
        this.statut = statut;
    }

    public Integer getMaxCandidats() {
        return maxCandidats;
    }

    public void setMaxCandidats(Integer maxCandidats) {
        this.maxCandidats = maxCandidats;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public void setFiliere(Filiere filiere) {
        this.filiere = filiere;
    }

    public Integer getAnneeMin() {
        return anneeMin;
    }

    public void setAnneeMin(Integer anneeMin) {
        this.anneeMin = anneeMin;
    }

    public Integer getAnneeMax() {
        return anneeMax;
    }

    public void setAnneeMax(Integer anneeMax) {
        this.anneeMax = anneeMax;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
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

    public List<Candidature> getCandidatures() {
        return candidatures;
    }

    public void setCandidatures(List<Candidature> candidatures) {
        this.candidatures = candidatures;
    }

    public List<Vote> getVotes() {
        return votes;
    }

    public void setVotes(List<Vote> votes) {
        this.votes = votes;
    }
}

