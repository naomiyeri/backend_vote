package com.example.backend_Vote.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class CandidatureRequest {
    @NotNull(message = "L'ID de l'élection est obligatoire")
    private Long electionId;
    
    private String photoUrl;
    
    @NotBlank(message = "L'URL du document d'identité est obligatoire")
    private String documentIdentiteUrl;
    
    @NotBlank(message = "La bio est obligatoire")
    private String bio;
    
    @NotBlank(message = "Le programme est obligatoire")
    private String programme;

    // Constructeurs
    public CandidatureRequest() {
    }

    public CandidatureRequest(Long electionId, String photoUrl, String documentIdentiteUrl, String bio, String programme) {
        this.electionId = electionId;
        this.photoUrl = photoUrl;
        this.documentIdentiteUrl = documentIdentiteUrl;
        this.bio = bio;
        this.programme = programme;
    }

    // Getters et Setters
    public Long getElectionId() {
        return electionId;
    }

    public void setElectionId(Long electionId) {
        this.electionId = electionId;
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
}







