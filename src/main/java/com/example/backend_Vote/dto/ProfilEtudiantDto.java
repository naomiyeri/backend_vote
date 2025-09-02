package com.example.backend_Vote.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public class ProfilEtudiantDto {
    private Long id;
    
    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;
    
    @NotNull(message = "La filière est obligatoire")
    private Long filiereId;
    
    @NotNull(message = "L'année d'entrée est obligatoire")
    @Min(value = 2000, message = "L'année d'entrée doit être supérieure à 2000")
    @Max(value = 2030, message = "L'année d'entrée doit être inférieure à 2030")
    private Integer anneeEntree;
    
    private String promotion;
    private Boolean profilComplete;
    
    // Informations de la filière (pour l'affichage)
    private String nomFiliere;
    private String codeFiliere;

    // Constructeurs
    public ProfilEtudiantDto() {
    }

    public ProfilEtudiantDto(Long id, String matricule, Long filiereId, Integer anneeEntree, String promotion, Boolean profilComplete, String nomFiliere, String codeFiliere) {
        this.id = id;
        this.matricule = matricule;
        this.filiereId = filiereId;
        this.anneeEntree = anneeEntree;
        this.promotion = promotion;
        this.profilComplete = profilComplete;
        this.nomFiliere = nomFiliere;
        this.codeFiliere = codeFiliere;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public Long getFiliereId() {
        return filiereId;
    }

    public void setFiliereId(Long filiereId) {
        this.filiereId = filiereId;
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

    public String getNomFiliere() {
        return nomFiliere;
    }

    public void setNomFiliere(String nomFiliere) {
        this.nomFiliere = nomFiliere;
    }

    public String getCodeFiliere() {
        return codeFiliere;
    }

    public void setCodeFiliere(String codeFiliere) {
        this.codeFiliere = codeFiliere;
    }
}


