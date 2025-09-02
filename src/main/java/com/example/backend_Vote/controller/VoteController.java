package com.example.backend_Vote.controller;

import com.example.backend_Vote.dto.VoteDto;
import com.example.backend_Vote.dto.VoteRequest;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.service.VoteService;
import com.example.backend_Vote.service.SecurityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/votes")
@CrossOrigin(origins = "http://localhost:4200")
public class VoteController {
    
    @Autowired
    private VoteService voteService;
    
    @Autowired
    private SecurityService securityService;
    
    // Voter pour une candidature
    @PostMapping
    public ResponseEntity<VoteDto> vote(
            @Valid @RequestBody VoteRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        Utilisateur electeur = securityService.getCurrentUser(authentication);
        VoteDto vote = voteService.vote(request, electeur, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(vote);
    }
    
    // Obtenir tous les votes d'une élection (admin seulement)
    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<VoteDto>> getVotesByElection(
            @PathVariable Long electionId,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        List<VoteDto> votes = voteService.getVotesByElection(electionId, user);
        return ResponseEntity.ok(votes);
    }
    
    // Obtenir les votes d'un utilisateur
    @GetMapping("/utilisateur/{userId}")
    public ResponseEntity<List<VoteDto>> getVotesByUser(
            @PathVariable Long userId,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        List<VoteDto> votes = voteService.getVotesByUser(userId, user);
        return ResponseEntity.ok(votes);
    }
    
    // Vérifier si un utilisateur a voté pour une élection
    @GetMapping("/verifier/{electionId}")
    public ResponseEntity<Map<String, Boolean>> hasVoted(
            @PathVariable Long electionId,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        boolean hasVoted = voteService.hasVoted(electionId, user.getId());
        return ResponseEntity.ok(Map.of("hasVoted", hasVoted));
    }
    
    // Obtenir les statistiques de vote pour une élection (admin seulement)
    @GetMapping("/statistiques/{electionId}")
    public ResponseEntity<List<Object[]>> getVoteStatistics(
            @PathVariable Long electionId,
            Authentication authentication) {
        Utilisateur user = securityService.getCurrentUser(authentication);
        List<Object[]> statistics = voteService.getVoteStatistics(electionId, user);
        return ResponseEntity.ok(statistics);
    }
    
    // Obtenir le nombre total de votes pour une élection
    @GetMapping("/total/{electionId}")
    public ResponseEntity<Map<String, Long>> getTotalVotesForElection(@PathVariable Long electionId) {
        long totalVotes = voteService.getTotalVotesForElection(electionId);
        return ResponseEntity.ok(Map.of("totalVotes", totalVotes));
    }
    
    // Obtenir le nombre de votes pour une candidature
    @GetMapping("/candidature/{candidatureId}")
    public ResponseEntity<Map<String, Long>> getVotesForCandidature(@PathVariable Long candidatureId) {
        long votes = voteService.getVotesForCandidature(candidatureId);
        return ResponseEntity.ok(Map.of("votes", votes));
    }
    
    // Annuler un vote (admin seulement)
    @DeleteMapping("/{voteId}")
    public ResponseEntity<Void> cancelVote(
            @PathVariable Long voteId,
            Authentication authentication) {
        Utilisateur admin = securityService.getCurrentUser(authentication);
        voteService.cancelVote(voteId, admin);
        return ResponseEntity.noContent().build();
    }
}







