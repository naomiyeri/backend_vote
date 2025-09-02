package com.example.backend_Vote.dto;

import com.example.backend_Vote.entity.StatutElection;
import com.example.backend_Vote.entity.TypeElection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class ElectionDto {
    private Long id;
    private String titre;
    private String description;
    private TypeElection typeElection;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String regles;
    private String photoUrl;
    private StatutElection statut;
    private Integer maxCandidats;
    private Boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    
    // Informations d'éligibilité
    private Long filiereId;
    private String nomFiliere;
    private Integer anneeMin;
    private Integer anneeMax;
    
    // Informations pour l'utilisateur connecté
    private Boolean peutVoter;
    private String raisonNonEligibilite;
    private Boolean aVote;
    
    // Statistiques
    private Integer nombreCandidats;
    private Integer nombreVotes;
    private List<CandidatureDto> candidatures;

    // Constructeurs
    public ElectionDto() {
    }

    public ElectionDto(Long id, String titre, String description, TypeElection typeElection, LocalDateTime dateDebut, LocalDateTime dateFin, String regles, String photoUrl, StatutElection statut, Integer maxCandidats, Boolean actif, LocalDateTime dateCreation, LocalDateTime dateModification, Long filiereId, String nomFiliere, Integer anneeMin, Integer anneeMax, boolean peutVoter, String raisonNonEligibilite, boolean aVote, int nombreCandidats, int nombreVotes, List<CandidatureDto> candidatures) {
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
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.dateModification = dateModification;
        this.filiereId = filiereId;
        this.nomFiliere = nomFiliere;
        this.anneeMin = anneeMin;
        this.anneeMax = anneeMax;
        this.peutVoter = peutVoter;
        this.raisonNonEligibilite = raisonNonEligibilite;
        this.aVote = aVote;
        this.nombreCandidats = nombreCandidats;
        this.nombreVotes = nombreVotes;
        this.candidatures = candidatures;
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

    public Long getFiliereId() {
        return filiereId;
    }

    public void setFiliereId(Long filiereId) {
        this.filiereId = filiereId;
    }

    public String getNomFiliere() {
        return nomFiliere;
    }

    public void setNomFiliere(String nomFiliere) {
        this.nomFiliere = nomFiliere;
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

    public boolean isPeutVoter() {
        return peutVoter;
    }

    public void setPeutVoter(boolean peutVoter) {
        this.peutVoter = peutVoter;
    }

    public String getRaisonNonEligibilite() {
        return raisonNonEligibilite;
    }

    public void setRaisonNonEligibilite(String raisonNonEligibilite) {
        this.raisonNonEligibilite = raisonNonEligibilite;
    }

    public boolean isAVote() {
        return aVote;
    }

    public void setAVote(boolean aVote) {
        this.aVote = aVote;
    }

    public int getNombreCandidats() {
        return nombreCandidats;
    }

    public void setNombreCandidats(int nombreCandidats) {
        this.nombreCandidats = nombreCandidats;
    }

    public int getNombreVotes() {
        return nombreVotes;
    }

    public void setNombreVotes(int nombreVotes) {
        this.nombreVotes = nombreVotes;
    }

    public List<CandidatureDto> getCandidatures() {
        return candidatures;
    }

    public void setCandidatures(List<CandidatureDto> candidatures) {
        this.candidatures = candidatures;
    }
}





