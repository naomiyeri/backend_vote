package com.example.backend_Vote.repository;

import com.example.backend_Vote.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    
    // Trouver tous les votes d'une élection
    List<Vote> findByElectionId(Long electionId);
    
    // Trouver les votes d'un électeur
    List<Vote> findByElecteurId(Long electeurId);
    
    // Trouver le vote d'un électeur pour une élection spécifique
    Optional<Vote> findByElectionIdAndElecteurId(Long electionId, Long electeurId);
    
    // Vérifier si un électeur a déjà voté pour une élection
    boolean existsByElectionIdAndElecteurId(Long electionId, Long electeurId);
    
    // Compter les votes pour une candidature
    long countByCandidatureIdAndActifTrue(Long candidatureId);
    
    // Compter les votes pour une élection
    long countByElectionIdAndActifTrue(Long electionId);
    
    // Trouver les votes pour une candidature
    List<Vote> findByCandidatureId(Long candidatureId);
    
    // Statistiques de vote pour une élection
    @Query("SELECT v.candidature.id, COUNT(v) FROM Vote v WHERE v.election.id = :electionId AND v.actif = true GROUP BY v.candidature.id")
    List<Object[]> getVoteStatisticsByElection(@Param("electionId") Long electionId);
    
    // Trouver les votes récents
    @Query("SELECT v FROM Vote v WHERE v.election.id = :electionId ORDER BY v.dateVote DESC")
    List<Vote> findVotesRecentsByElection(@Param("electionId") Long electionId);
    
    // Compter tous les votes actifs
    long countByActifTrue();
}





