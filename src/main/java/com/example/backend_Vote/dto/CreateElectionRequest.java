package com.example.backend_Vote.dto;

import com.example.backend_Vote.entity.TypeElection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import java.time.LocalDateTime;

public class CreateElectionRequest {
    @NotBlank(message = "Le titre est obligatoire")
    private String titre;
    
    private String description;
    
    @NotNull(message = "Le type d'élection est obligatoire")
    private TypeElection typeElection;
    
    @NotNull(message = "La date de début est obligatoire")
    @Future(message = "La date de début doit être dans le futur")
    private LocalDateTime dateDebut;
    
    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDateTime dateFin;
    
    private String regles;
    
    @NotBlank(message = "L'URL de la photo est obligatoire")
    private String photoUrl;
    
    private Integer maxCandidats;
    
    // Champs pour les restrictions d'éligibilité
    private Long filiereId; // Pour les élections de filière
    
    @Min(value = 2000, message = "L'année minimum doit être supérieure à 2000")
    @Max(value = 2030, message = "L'année minimum doit être inférieure à 2030")
    private Integer anneeMin;
    
    @Min(value = 2000, message = "L'année maximum doit être supérieure à 2000")
    @Max(value = 2030, message = "L'année maximum doit être inférieure à 2030")
    private Integer anneeMax;

    // Constructeurs
    public CreateElectionRequest() {
    }

    public CreateElectionRequest(String titre, String description, TypeElection typeElection, LocalDateTime dateDebut, LocalDateTime dateFin, String regles, String photoUrl, Integer maxCandidats, Long filiereId, Integer anneeMin, Integer anneeMax) {
        this.titre = titre;
        this.description = description;
        this.typeElection = typeElection;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.regles = regles;
        this.photoUrl = photoUrl;
        this.maxCandidats = maxCandidats;
        this.filiereId = filiereId;
        this.anneeMin = anneeMin;
        this.anneeMax = anneeMax;
    }

    // Getters et Setters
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

    public Integer getMaxCandidats() {
        return maxCandidats;
    }

    public void setMaxCandidats(Integer maxCandidats) {
        this.maxCandidats = maxCandidats;
    }

    public Long getFiliereId() {
        return filiereId;
    }

    public void setFiliereId(Long filiereId) {
        this.filiereId = filiereId;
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
}





