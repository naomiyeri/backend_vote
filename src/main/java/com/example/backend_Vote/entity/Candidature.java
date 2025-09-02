package com.example.backend_Vote.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidature")
@EntityListeners(AuditingEntityListener.class)
public class Candidature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    private Utilisateur candidat;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "document_identite_url")
    private String documentIdentiteUrl;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "programme", columnDefinition = "TEXT")
    private String programme;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    @Column(name = "motif_rejet")
    private String motifRejet;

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
    @OneToMany(mappedBy = "candidature", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<Vote> votesRecus;

    // Méthodes utilitaires
    public boolean estValidee() {
        return statut == StatutCandidature.VALIDEE;
    }

    public boolean estRejetee() {
        return statut == StatutCandidature.REJETEE;
    }

    public boolean estEnAttente() {
        return statut == StatutCandidature.EN_ATTENTE;
    }

    // Constructeurs
    public Candidature() {
    }

    public Candidature(Long id, Election election, Utilisateur candidat, String photoUrl, String documentIdentiteUrl, String bio, String programme, StatutCandidature statut, String motifRejet, Boolean actif, LocalDateTime dateCreation, LocalDateTime dateModification) {
        this.id = id;
        this.election = election;
        this.candidat = candidat;
        this.photoUrl = photoUrl;
        this.documentIdentiteUrl = documentIdentiteUrl;
        this.bio = bio;
        this.programme = programme;
        this.statut = statut;
        this.motifRejet = motifRejet;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Election getElection() {
        return election;
    }

    public void setElection(Election election) {
        this.election = election;
    }

    public Utilisateur getCandidat() {
        return candidat;
    }

    public void setCandidat(Utilisateur candidat) {
        this.candidat = candidat;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getDocumentIdentiteUrl() {
        return documentIdentiteUrl;
    }

    public void setDocumentIdentiteUrl(String documentIdentiteUrl) {
        this.documentIdentiteUrl = documentIdentiteUrl;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }

    public StatutCandidature getStatut() {
        return statut;
    }

    public void setStatut(StatutCandidature statut) {
        this.statut = statut;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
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

    public java.util.List<Vote> getVotesRecus() {
        return votesRecus;
    }

    public void setVotesRecus(java.util.List<Vote> votesRecus) {
        this.votesRecus = votesRecus;
    }
}

