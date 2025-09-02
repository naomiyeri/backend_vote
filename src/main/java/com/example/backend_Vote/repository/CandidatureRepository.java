package com.example.backend_Vote.repository;

import com.example.backend_Vote.entity.Candidature;
import com.example.backend_Vote.entity.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    
    // Trouver toutes les candidatures d'une élection
    List<Candidature> findByElectionId(Long electionId);
    
    // Trouver les candidatures par statut pour une élection
    List<Candidature> findByElectionIdAndStatut(Long electionId, StatutCandidature statut);
    
    // Trouver les candidatures validées d'une élection
    List<Candidature> findByElectionIdAndStatutAndActifTrue(Long electionId, StatutCandidature statut);
    
    // Trouver les candidatures d'un utilisateur
    List<Candidature> findByCandidatId(Long candidatId);
    
    // Trouver une candidature spécifique d'un utilisateur pour une élection
    Optional<Candidature> findByElectionIdAndCandidatId(Long electionId, Long candidatId);
    
    // Vérifier si un utilisateur a déjà candidaté pour une élection
    boolean existsByElectionIdAndCandidatId(Long electionId, Long candidatId);
    
    // Compter les candidatures validées pour une élection
    long countByElectionIdAndStatutAndActifTrue(Long electionId, StatutCandidature statut);
    
    // Trouver toutes les candidatures en attente
    @Query("SELECT c FROM Candidature c WHERE c.statut = 'EN_ATTENTE' AND c.actif = true")
    List<Candidature> findCandidaturesEnAttente();
}













