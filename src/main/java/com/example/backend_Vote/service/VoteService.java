package com.example.backend_Vote.service;

import com.example.backend_Vote.dto.VoteDto;
import com.example.backend_Vote.dto.VoteRequest;
import com.example.backend_Vote.entity.Candidature;
import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.ProfilEtudiant;
import com.example.backend_Vote.entity.StatutCandidature;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.entity.Vote;
import com.example.backend_Vote.exception.CandidatureNotFoundException;
import com.example.backend_Vote.exception.ElectionNotFoundException;
import com.example.backend_Vote.exception.UnauthorizedException;
import com.example.backend_Vote.exception.VoteAlreadyExistsException;
import com.example.backend_Vote.repository.CandidatureRepository;
import com.example.backend_Vote.repository.ElectionRepository;
import com.example.backend_Vote.repository.ProfilEtudiantRepository;
import com.example.backend_Vote.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VoteService {
    
    @Autowired
    private VoteRepository voteRepository;
    
    @Autowired
    private ElectionRepository electionRepository;
    
    @Autowired
    private CandidatureRepository candidatureRepository;
    
    @Autowired
    private ProfilEtudiantRepository profilEtudiantRepository;
    
    // Voter pour une candidature
    public VoteDto vote(VoteRequest request, Utilisateur electeur, HttpServletRequest httpRequest) {
        // Vérifier que l'élection existe
        Election election = electionRepository.findById(request.getElectionId())
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + request.getElectionId()));
        
        // Vérifier que l'élection est en cours
        if (!election.peutVoter()) {
            throw new UnauthorizedException("Le vote n'est pas ouvert pour cette élection");
        }
        
        // Vérifier que l'utilisateur est un étudiant
        if (electeur.getRole() != com.example.backend_Vote.entity.Role.ETUDIANT) {
            throw new UnauthorizedException("Seuls les étudiants peuvent voter");
        }
        
        // Vérifier que l'utilisateur a un profil étudiant complet
        ProfilEtudiant profilEtudiant = profilEtudiantRepository.findByUtilisateurId(electeur.getId())
                .orElseThrow(() -> new UnauthorizedException("Vous devez compléter votre profil étudiant avant de voter"));
        
        if (!profilEtudiant.estProfilComplet()) {
            throw new UnauthorizedException("Votre profil étudiant est incomplet. Veuillez compléter vos informations (matricule, filière, année)");
        }
        
        // Vérifier l'éligibilité de l'utilisateur pour cette élection
        if (!election.estEligible(profilEtudiant)) {
            String raison = election.getRaisonNonEligibilite(profilEtudiant);
            throw new UnauthorizedException(raison);
        }
        
        // Vérifier que l'utilisateur n'a pas déjà voté
        if (voteRepository.existsByElectionIdAndElecteurId(request.getElectionId(), electeur.getId())) {
            throw new VoteAlreadyExistsException("Vous avez déjà voté pour cette élection");
        }
        
        // Vérifier que la candidature existe et appartient à cette élection
        Candidature candidature = candidatureRepository.findById(request.getCandidatureId())
                .orElseThrow(() -> new CandidatureNotFoundException("Candidature non trouvée avec l'ID: " + request.getCandidatureId()));
        
        if (!candidature.getElection().getId().equals(request.getElectionId())) {
            throw new UnauthorizedException("La candidature n'appartient pas à cette élection");
        }
        
        // Vérifier que la candidature est validée
        if (!candidature.estValidee()) {
            throw new UnauthorizedException("Vous ne pouvez voter que pour des candidatures validées");
        }
        
        // Créer le vote
        Vote vote = new Vote();
        vote.setElection(election);
        vote.setElecteur(electeur);
        vote.setCandidature(candidature);
        vote.setIpAddress(getClientIpAddress(httpRequest));
        vote.setUserAgent(httpRequest.getHeader("User-Agent"));
        
        Vote savedVote = voteRepository.save(vote);
        return convertToDto(savedVote);
    }
    
    // Obtenir tous les votes d'une élection (admin seulement)
    public List<VoteDto> getVotesByElection(Long electionId, Utilisateur user) {
        if (!user.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent voir tous les votes");
        }
        
        return voteRepository.findByElectionId(electionId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Obtenir les votes d'un utilisateur
    public List<VoteDto> getVotesByUser(Long userId, Utilisateur user) {
        // Un utilisateur ne peut voir que ses propres votes
        if (!user.getId().equals(userId) && !user.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Vous ne pouvez voir que vos propres votes");
        }
        
        return voteRepository.findByElecteurId(userId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Vérifier si un utilisateur a voté pour une élection
    public boolean hasVoted(Long electionId, Long userId) {
        return voteRepository.existsByElectionIdAndElecteurId(electionId, userId);
    }
    
    // Obtenir les statistiques de vote pour une élection (admin seulement)
    public List<Object[]> getVoteStatistics(Long electionId, Utilisateur user) {
        if (!user.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent voir les statistiques");
        }
        
        return voteRepository.getVoteStatisticsByElection(electionId);
    }
    
    // Obtenir le nombre total de votes pour une élection
    public long getTotalVotesForElection(Long electionId) {
        return voteRepository.countByElectionIdAndActifTrue(electionId);
    }
    
    // Obtenir le nombre de votes pour une candidature
    public long getVotesForCandidature(Long candidatureId) {
        return voteRepository.countByCandidatureIdAndActifTrue(candidatureId);
    }
    
    // Annuler un vote (admin seulement)
    public void cancelVote(Long voteId, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent annuler des votes");
        }
        
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new RuntimeException("Vote non trouvé avec l'ID: " + voteId));
        
        vote.setActif(false);
        voteRepository.save(vote);
    }
    
    // Convertir une entité Vote en DTO
    private VoteDto convertToDto(Vote vote) {
        VoteDto dto = new VoteDto();
        dto.setId(vote.getId());
        dto.setElectionId(vote.getElection().getId());
        dto.setElecteurId(vote.getElecteur().getId());
        dto.setCandidatureId(vote.getCandidature().getId());
        dto.setNomElecteur(vote.getElecteur().getNom());
        dto.setPrenomElecteur(vote.getElecteur().getPrenom());
        dto.setNomCandidat(vote.getCandidature().getCandidat().getNom());
        dto.setPrenomCandidat(vote.getCandidature().getCandidat().getPrenom());
        dto.setDateVote(vote.getDateVote());
        dto.setIpAddress(vote.getIpAddress());
        dto.setUserAgent(vote.getUserAgent());
        dto.setActif(vote.getActif());
        
        return dto;
    }
    
    // Obtenir l'adresse IP du client
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}





