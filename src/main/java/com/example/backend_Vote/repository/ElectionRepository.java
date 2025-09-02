package com.example.backend_Vote.repository;

import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.StatutElection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ElectionRepository extends JpaRepository<Election, Long> {
    
    // Trouver toutes les élections actives
    List<Election> findByActifTrue();
    
    // Trouver les élections par statut
    List<Election> findByStatut(StatutElection statut);
    
    // Trouver les élections en cours
    @Query("SELECT e FROM Election e WHERE e.statut = :statut AND e.dateDebut <= :maintenant AND e.dateFin >= :maintenant")
    List<Election> findElectionsEnCours(@Param("statut") StatutElection statut, @Param("maintenant") LocalDateTime maintenant);
    
    // Trouver les élections où les candidatures sont ouvertes
    List<Election> findByStatutIn(List<StatutElection> statuts);
    
    // Trouver les élections terminées
    @Query("SELECT e FROM Election e WHERE e.dateFin < :maintenant")
    List<Election> findElectionsTerminees(@Param("maintenant") LocalDateTime maintenant);
    
    // Trouver les élections où un utilisateur peut voter
    @Query("SELECT e FROM Election e WHERE e.statut = 'EN_COURS' AND e.dateDebut <= :maintenant AND e.dateFin >= :maintenant")
    List<Election> findElectionsOuvertesPourVote(@Param("maintenant") LocalDateTime maintenant);
    
    // Compter les élections actives
    long countByActifTrue();
}

