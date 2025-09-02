package com.example.backend_Vote.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class VoteDto {
    private Long id;
    private Long electionId;
    private Long electeurId;
    private Long candidatureId;
    private String nomElecteur;
    private String prenomElecteur;
    private String nomCandidat;
    private String prenomCandidat;
    private LocalDateTime dateVote;
    private String ipAddress;
    private String userAgent;
    private Boolean actif;

    // Constructeurs
    public VoteDto() {
    }

    public VoteDto(Long id, Long electionId, Long electeurId, Long candidatureId, String nomElecteur, String prenomElecteur, String nomCandidat, String prenomCandidat, LocalDateTime dateVote, String ipAddress, String userAgent, Boolean actif) {
        this.id = id;
        this.electionId = electionId;
        this.electeurId = electeurId;
        this.candidatureId = candidatureId;
        this.nomElecteur = nomElecteur;
        this.prenomElecteur = prenomElecteur;
        this.nomCandidat = nomCandidat;
        this.prenomCandidat = prenomCandidat;
        this.dateVote = dateVote;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.actif = actif;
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

    public Long getElecteurId() {
        return electeurId;
    }

    public void setElecteurId(Long electeurId) {
        this.electeurId = electeurId;
    }

    public Long getCandidatureId() {
        return candidatureId;
    }

    public void setCandidatureId(Long candidatureId) {
        this.candidatureId = candidatureId;
    }

    public String getNomElecteur() {
        return nomElecteur;
    }

    public void setNomElecteur(String nomElecteur) {
        this.nomElecteur = nomElecteur;
    }

    public String getPrenomElecteur() {
        return prenomElecteur;
    }

    public void setPrenomElecteur(String prenomElecteur) {
        this.prenomElecteur = prenomElecteur;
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

    public LocalDateTime getDateVote() {
        return dateVote;
    }

    public void setDateVote(LocalDateTime dateVote) {
        this.dateVote = dateVote;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}







