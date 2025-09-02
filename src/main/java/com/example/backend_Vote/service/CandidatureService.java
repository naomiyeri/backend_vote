package com.example.backend_Vote.service;

import com.example.backend_Vote.dto.CandidatureDto;
import com.example.backend_Vote.dto.CandidatureRequest;
import com.example.backend_Vote.entity.Candidature;
import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.StatutCandidature;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.exception.CandidatureNotFoundException;
import com.example.backend_Vote.exception.ElectionNotFoundException;
import com.example.backend_Vote.exception.UnauthorizedException;
import com.example.backend_Vote.repository.CandidatureRepository;
import com.example.backend_Vote.repository.ElectionRepository;
import com.example.backend_Vote.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CandidatureService {
    
    @Autowired
    private CandidatureRepository candidatureRepository;
    
    @Autowired
    private ElectionRepository electionRepository;
    
    @Autowired
    private VoteRepository voteRepository;
    
    // Soumettre une candidature
    public CandidatureDto submitCandidature(CandidatureRequest request, Utilisateur candidat) {
        Election election = electionRepository.findById(request.getElectionId())
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + request.getElectionId()));
        
        if (!election.peutAccepterCandidatures()) {
            throw new UnauthorizedException("Les candidatures ne sont pas ouvertes pour cette élection");
        }
        
        if (candidatureRepository.existsByElectionIdAndCandidatId(request.getElectionId(), candidat.getId())) {
            throw new UnauthorizedException("Vous avez déjà soumis une candidature pour cette élection");
        }
        
        Candidature candidature = new Candidature();
        candidature.setElection(election);
        candidature.setCandidat(candidat);
        candidature.setPhotoUrl(request.getPhotoUrl());
        candidature.setDocumentIdentiteUrl(request.getDocumentIdentiteUrl());
        candidature.setBio(request.getBio());
        candidature.setProgramme(request.getProgramme());
        candidature.setStatut(StatutCandidature.EN_ATTENTE);
        
        Candidature savedCandidature = candidatureRepository.save(candidature);
        return convertToDto(savedCandidature);
    }
    
    // Obtenir toutes les candidatures d'une élection
    public List<CandidatureDto> getCandidaturesByElection(Long electionId) {
        return candidatureRepository.findByElectionId(electionId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Obtenir les candidatures validées d'une élection
    public List<CandidatureDto> getCandidaturesValideesByElection(Long electionId) {
        return candidatureRepository.findByElectionIdAndStatutAndActifTrue(electionId, StatutCandidature.VALIDEE)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Obtenir les candidatures en attente (admin seulement)
    public List<CandidatureDto> getCandidaturesEnAttente() {
        return candidatureRepository.findCandidaturesEnAttente()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Valider une candidature (admin seulement)
    public CandidatureDto validateCandidature(Long candidatureId, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent valider les candidatures");
        }
        
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new CandidatureNotFoundException("Candidature non trouvée avec l'ID: " + candidatureId));
        
        candidature.setStatut(StatutCandidature.VALIDEE);
        Candidature savedCandidature = candidatureRepository.save(candidature);
        return convertToDto(savedCandidature);
    }
    
    // Rejeter une candidature (admin seulement)
    public CandidatureDto rejectCandidature(Long candidatureId, String motifRejet, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent rejeter les candidatures");
        }
        
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new CandidatureNotFoundException("Candidature non trouvée avec l'ID: " + candidatureId));
        
        candidature.setStatut(StatutCandidature.REJETEE);
        candidature.setMotifRejet(motifRejet);
        Candidature savedCandidature = candidatureRepository.save(candidature);
        return convertToDto(savedCandidature);
    }
    
    // Obtenir les candidatures d'un utilisateur
    public List<CandidatureDto> getCandidaturesByUser(Long userId) {
        return candidatureRepository.findByCandidatId(userId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Supprimer une candidature
    public void deleteCandidature(Long candidatureId, Utilisateur user) {
        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new CandidatureNotFoundException("Candidature non trouvée avec l'ID: " + candidatureId));
        
        // Seul le candidat ou un admin peut supprimer la candidature
        if (!candidature.getCandidat().getId().equals(user.getId()) && 
            !user.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Vous n'êtes pas autorisé à supprimer cette candidature");
        }
        
        candidature.setActif(false);
        candidatureRepository.save(candidature);
    }
    
    // Convertir une entité Candidature en DTO
    private CandidatureDto convertToDto(Candidature candidature) {
        CandidatureDto dto = new CandidatureDto();
        dto.setId(candidature.getId());
        dto.setElectionId(candidature.getElection().getId());
        dto.setCandidatId(candidature.getCandidat().getId());
        dto.setNomCandidat(candidature.getCandidat().getNom());
        dto.setPrenomCandidat(candidature.getCandidat().getPrenom());
        dto.setEmailCandidat(candidature.getCandidat().getEmail());
        dto.setPhotoUrl(candidature.getPhotoUrl());
        dto.setDocumentIdentiteUrl(candidature.getDocumentIdentiteUrl());
        dto.setBio(candidature.getBio());
        dto.setProgramme(candidature.getProgramme());
        dto.setStatut(candidature.getStatut());
        dto.setMotifRejet(candidature.getMotifRejet());
        dto.setActif(candidature.getActif());
        dto.setDateCreation(candidature.getDateCreation());
        dto.setDateModification(candidature.getDateModification());
        
        // Calculer le nombre de votes
        dto.setNombreVotes((int) voteRepository.countByCandidatureIdAndActifTrue(candidature.getId()));
        
        return dto;
    }
}







