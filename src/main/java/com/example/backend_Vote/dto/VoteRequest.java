package com.example.backend_Vote.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

public class VoteRequest {
    @NotNull(message = "L'ID de l'élection est obligatoire")
    private Long electionId;
    
    @NotNull(message = "L'ID de la candidature est obligatoire")
    private Long candidatureId;

    // Constructeurs
    public VoteRequest() {
    }

    public VoteRequest(Long electionId, Long candidatureId) {
        this.electionId = electionId;
        this.candidatureId = candidatureId;
    }

    // Getters et Setters
    public Long getElectionId() {
        return electionId;
    }

    public void setElectionId(Long electionId) {
        this.electionId = electionId;
    }

    public Long getCandidatureId() {
        return candidatureId;
    }

    public void setCandidatureId(Long candidatureId) {
        this.candidatureId = candidatureId;
    }
}







