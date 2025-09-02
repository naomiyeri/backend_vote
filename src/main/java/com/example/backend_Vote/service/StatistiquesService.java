package com.example.backend_Vote.service;

import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.repository.ElectionRepository;
import com.example.backend_Vote.repository.ProfilEtudiantRepository;
import com.example.backend_Vote.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StatistiquesService {

    @Autowired
    private ProfilEtudiantRepository profilEtudiantRepository;
    
    @Autowired
    private VoteRepository voteRepository;
    
    @Autowired
    private ElectionRepository electionRepository;

    // Obtenir les statistiques d'éligibilité pour une élection
    public Map<String, Object> getStatistiquesEligibilite(Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Élection non trouvée"));

        Map<String, Object> statistiques = new HashMap<>();

        if (election.getTypeElection() == com.example.backend_Vote.entity.TypeElection.GLOBALE) {
            // Élection globale
            long totalEligibles = profilEtudiantRepository.countByAnneeRange(
                    election.getAnneeMin(), election.getAnneeMax());
            long totalVotes = voteRepository.countByElectionIdAndActifTrue(electionId);
            
            statistiques.put("typeElection", "GLOBALE");
            statistiques.put("totalEligibles", totalEligibles);
            statistiques.put("totalVotes", totalVotes);
            statistiques.put("tauxParticipation", totalEligibles > 0 ? (double) totalVotes / totalEligibles * 100 : 0);
            statistiques.put("anneeMin", election.getAnneeMin());
            statistiques.put("anneeMax", election.getAnneeMax());
            
        } else if (election.getTypeElection() == com.example.backend_Vote.entity.TypeElection.FILIERE) {
            // Élection de filière
            long totalEligibles = profilEtudiantRepository.countByFiliereAndAnneeRange(
                    election.getFiliere().getId(), election.getAnneeMin(), election.getAnneeMax());
            long totalVotes = voteRepository.countByElectionIdAndActifTrue(electionId);
            
            statistiques.put("typeElection", "FILIERE");
            statistiques.put("filiere", election.getFiliere().getNom());
            statistiques.put("totalEligibles", totalEligibles);
            statistiques.put("totalVotes", totalVotes);
            statistiques.put("tauxParticipation", totalEligibles > 0 ? (double) totalVotes / totalEligibles * 100 : 0);
            statistiques.put("anneeMin", election.getAnneeMin());
            statistiques.put("anneeMax", election.getAnneeMax());
        }

        return statistiques;
    }

    // Obtenir les statistiques globales du système
    public Map<String, Object> getStatistiquesGlobales() {
        Map<String, Object> statistiques = new HashMap<>();

        // Nombre total d'étudiants avec profil complet
        long totalEtudiants = profilEtudiantRepository.count();
        
        // Nombre d'élections actives
        long totalElections = electionRepository.countByActifTrue();
        
        // Nombre total de votes
        long totalVotes = voteRepository.countByActifTrue();

        statistiques.put("totalEtudiants", totalEtudiants);
        statistiques.put("totalElections", totalElections);
        statistiques.put("totalVotes", totalVotes);

        return statistiques;
    }

    // Obtenir les statistiques par filière
    public Map<String, Object> getStatistiquesParFiliere() {
        // Cette méthode pourrait être implémentée pour obtenir des statistiques détaillées par filière
        // Pour l'instant, retournons les statistiques de base
        return getStatistiquesGlobales();
    }
}


