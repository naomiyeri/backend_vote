package com.example.backend_Vote.dto;

import com.example.backend_Vote.entity.StatutCandidature;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class CandidatureDto {
    private Long id;
    private Long electionId;
    private Long candidatId;
    private String nomCandidat;
    private String prenomCandidat;
    private String emailCandidat;
    private String photoUrl;
    private String documentIdentiteUrl;
    private String bio;
    private String programme;
    private StatutCandidature statut;
    private String motifRejet;
    private Boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private Integer nombreVotes;

    // Constructeurs
    public CandidatureDto() {
    }

    public CandidatureDto(Long id, Long electionId, Long candidatId, String nomCandidat, String prenomCandidat, String emailCandidat, String photoUrl, String documentIdentiteUrl, String bio, String programme, StatutCandidature statut, String motifRejet, Boolean actif, LocalDateTime dateCreation, LocalDateTime dateModification, Integer nombreVotes) {
        this.id = id;
        this.electionId = electionId;
        this.candidatId = candidatId;
        this.nomCandidat = nomCandidat;
        this.prenomCandidat = prenomCandidat;
        this.emailCandidat = emailCandidat;
        this.photoUrl = photoUrl;
        this.documentIdentiteUrl = documentIdentiteUrl;
        this.bio = bio;
        this.programme = programme;
        this.statut = statut;
        this.motifRejet = motifRejet;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
        this.nombreVotes = nombreVotes;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getElectionId() {
        return electionId;
    }

    public void setElectionId(Long electionId) {
        this.electionId = electionId;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public void setCandidatId(Long candidatId) {
        this.candidatId = candidatId;
    }

    public String getNomCandidat() {
        return nomCandidat;
    }

    public void setNomCandidat(String nomCandidat) {
        this.nomCandidat = nomCandidat;
    }

    public String getPrenomCandidat() {
        return prenomCandidat;
    }

    public void setPrenomCandidat(String prenomCandidat) {
        this.prenomCandidat = prenomCandidat;
    }

    public String getEmailCandidat() {
        return emailCandidat;
    }

    public void setEmailCandidat(String emailCandidat) {
        this.emailCandidat = emailCandidat;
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

    public Integer getNombreVotes() {
        return nombreVotes;
    }

    public void setNombreVotes(Integer nombreVotes) {
        this.nombreVotes = nombreVotes;
    }
}







