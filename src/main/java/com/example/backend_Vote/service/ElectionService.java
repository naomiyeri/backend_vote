package com.example.backend_Vote.service;

import com.example.backend_Vote.dto.ElectionDto;
import com.example.backend_Vote.dto.CreateElectionRequest;
import com.example.backend_Vote.entity.Election;
import com.example.backend_Vote.entity.Filiere;
import com.example.backend_Vote.entity.ProfilEtudiant;
import com.example.backend_Vote.entity.StatutElection;
import com.example.backend_Vote.entity.TypeElection;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.exception.ElectionNotFoundException;
import com.example.backend_Vote.exception.UnauthorizedException;
import com.example.backend_Vote.repository.ElectionRepository;
import com.example.backend_Vote.repository.CandidatureRepository;
import com.example.backend_Vote.repository.VoteRepository;
import com.example.backend_Vote.repository.FiliereRepository;
import com.example.backend_Vote.repository.ProfilEtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ElectionService {
    
    @Autowired
    private ElectionRepository electionRepository;
    
    @Autowired
    private CandidatureRepository candidatureRepository;
    
    @Autowired
    private VoteRepository voteRepository;
    
    @Autowired
    private FiliereRepository filiereRepository;
    
    @Autowired
    private ProfilEtudiantRepository profilEtudiantRepository;
    
    // Créer une nouvelle élection (admin seulement)
    public ElectionDto createElection(CreateElectionRequest request, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent créer des élections");
        }
        
        if (request.getDateDebut().isAfter(request.getDateFin())) {
            throw new IllegalArgumentException("La date de début doit être antérieure à la date de fin");
        }
        
        // Valider les restrictions d'éligibilité
        if (request.getTypeElection() == TypeElection.FILIERE && request.getFiliereId() == null) {
            throw new IllegalArgumentException("La filière est obligatoire pour une élection de filière");
        }
        
        if (request.getAnneeMin() != null && request.getAnneeMax() != null && 
            request.getAnneeMin() > request.getAnneeMax()) {
            throw new IllegalArgumentException("L'année minimum doit être inférieure à l'année maximum");
        }
        
        Election election = new Election();
        election.setTitre(request.getTitre());
        election.setDescription(request.getDescription());
        election.setTypeElection(request.getTypeElection());
        election.setDateDebut(request.getDateDebut());
        election.setDateFin(request.getDateFin());
        election.setRegles(request.getRegles());
        election.setPhotoUrl(request.getPhotoUrl());
        election.setMaxCandidats(request.getMaxCandidats());
        election.setStatut(StatutElection.BROUILLON);
        
        // Définir les restrictions d'éligibilité
        if (request.getFiliereId() != null) {
            Filiere filiere = filiereRepository.findById(request.getFiliereId())
                    .orElseThrow(() -> new IllegalArgumentException("Filière non trouvée"));
            election.setFiliere(filiere);
        }
        election.setAnneeMin(request.getAnneeMin());
        election.setAnneeMax(request.getAnneeMax());
        
        Election savedElection = electionRepository.save(election);
        return convertToDto(savedElection, null);
    }
    
    // Obtenir toutes les élections
    public List<ElectionDto> getAllElections() {
        return electionRepository.findByActifTrue()
                .stream()
                .map(election -> convertToDto(election, null))
                .collect(Collectors.toList());
    }
    
    // Obtenir toutes les élections avec informations d'éligibilité pour un utilisateur
    public List<ElectionDto> getAllElectionsWithEligibility(Utilisateur utilisateur) {
        final ProfilEtudiant profilEtudiant;
        if (utilisateur.getRole() == com.example.backend_Vote.entity.Role.ETUDIANT) {
            profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateur.getId()).orElse(null);
        } else {
            profilEtudiant = null;
        }
        
        return electionRepository.findByActifTrue()
                .stream()
                .map(election -> convertToDto(election, profilEtudiant))
                .collect(Collectors.toList());
    }
    
    // Obtenir une élection par ID
    public ElectionDto getElectionById(Long id) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + id));
        return convertToDto(election, null);
    }
    
    // Obtenir une élection par ID avec informations d'éligibilité pour un utilisateur
    public ElectionDto getElectionByIdWithEligibility(Long id, Utilisateur utilisateur) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + id));
        
        ProfilEtudiant profilEtudiant = null;
        if (utilisateur.getRole() == com.example.backend_Vote.entity.Role.ETUDIANT) {
            profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateur.getId()).orElse(null);
        }
        
        return convertToDto(election, profilEtudiant);
    }
    
    // Obtenir les élections en cours
    public List<ElectionDto> getElectionsEnCours() {
        return electionRepository.findElectionsEnCours(StatutElection.EN_COURS, LocalDateTime.now())
                .stream()
                .map(election -> convertToDto(election, null))
                .collect(Collectors.toList());
    }
    
    // Obtenir les élections en cours avec informations d'éligibilité pour un utilisateur
    public List<ElectionDto> getElectionsEnCoursWithEligibility(Utilisateur utilisateur) {
        final ProfilEtudiant profilEtudiant;
        if (utilisateur.getRole() == com.example.backend_Vote.entity.Role.ETUDIANT) {
            profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateur.getId()).orElse(null);
        } else {
            profilEtudiant = null;
        }
        
        return electionRepository.findElectionsEnCours(StatutElection.EN_COURS, LocalDateTime.now())
                .stream()
                .map(election -> convertToDto(election, profilEtudiant))
                .collect(Collectors.toList());
    }
    
    // Obtenir les élections où les candidatures sont ouvertes
    public List<ElectionDto> getElectionsCandidaturesOuvertes() {
        List<StatutElection> statuts = List.of(StatutElection.BROUILLON, StatutElection.CANDIDATURES_OUVERTES);
        return electionRepository.findByStatutIn(statuts)
                .stream()
                .map(election -> convertToDto(election, null))
                .collect(Collectors.toList());
    }
    
    // Mettre à jour le statut d'une élection (admin seulement)
    public ElectionDto updateElectionStatus(Long electionId, StatutElection newStatus, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent modifier le statut des élections");
        }
        
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + electionId));
        
        election.setStatut(newStatus);
        Election savedElection = electionRepository.save(election);
        return convertToDto(savedElection, null);
    }
    
    // Supprimer une élection (admin seulement)
    public void deleteElection(Long electionId, Utilisateur admin) {
        if (!admin.getRole().equals(com.example.backend_Vote.entity.Role.ADMIN)) {
            throw new UnauthorizedException("Seuls les administrateurs peuvent supprimer des élections");
        }
        
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + electionId));
        
        election.setActif(false);
        electionRepository.save(election);
    }
    
    // Vérifier l'éligibilité d'un utilisateur pour une élection
    public boolean estEligiblePourElection(Long electionId, Utilisateur utilisateur) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + electionId));
        
        if (utilisateur.getRole() != com.example.backend_Vote.entity.Role.ETUDIANT) {
            return false;
        }
        
        ProfilEtudiant profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateur.getId()).orElse(null);
        return election.estEligible(profilEtudiant);
    }
    
    // Obtenir la raison de non-éligibilité
    public String getRaisonNonEligibilite(Long electionId, Utilisateur utilisateur) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + electionId));
        
        if (utilisateur.getRole() != com.example.backend_Vote.entity.Role.ETUDIANT) {
            return "Seuls les étudiants peuvent voter";
        }
        
        ProfilEtudiant profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateur.getId()).orElse(null);
        return election.getRaisonNonEligibilite(profilEtudiant);
    }
    
    // Convertir une entité Election en DTO
    private ElectionDto convertToDto(Election election, ProfilEtudiant profilEtudiant) {
        ElectionDto dto = new ElectionDto();
        dto.setId(election.getId());
        dto.setTitre(election.getTitre());
        dto.setDescription(election.getDescription());
        dto.setTypeElection(election.getTypeElection());
        dto.setDateDebut(election.getDateDebut());
        dto.setDateFin(election.getDateFin());
        dto.setRegles(election.getRegles());
        dto.setPhotoUrl(election.getPhotoUrl());
        dto.setStatut(election.getStatut());
        dto.setMaxCandidats(election.getMaxCandidats());
        dto.setActif(election.getActif());
        dto.setDateCreation(election.getDateCreation());
        dto.setDateModification(election.getDateModification());
        
        // Informations d'éligibilité
        if (election.getFiliere() != null) {
            dto.setFiliereId(election.getFiliere().getId());
            dto.setNomFiliere(election.getFiliere().getNom());
        }
        dto.setAnneeMin(election.getAnneeMin());
        dto.setAnneeMax(election.getAnneeMax());
        
        // Informations pour l'utilisateur connecté
        if (profilEtudiant != null) {
            dto.setPeutVoter(election.estEligible(profilEtudiant) && election.peutVoter());
            dto.setRaisonNonEligibilite(election.getRaisonNonEligibilite(profilEtudiant));
            // Vérifier si l'utilisateur a déjà voté
            dto.setAVote(voteRepository.existsByElectionIdAndElecteurId(election.getId(), profilEtudiant.getUtilisateur().getId()));
        } else {
            dto.setPeutVoter(false);
            dto.setRaisonNonEligibilite("Seuls les étudiants peuvent voter");
            dto.setAVote(false);
        }
        
        // Calculer les statistiques
        dto.setNombreCandidats((int) candidatureRepository.countByElectionIdAndStatutAndActifTrue(
                election.getId(), com.example.backend_Vote.entity.StatutCandidature.VALIDEE));
        dto.setNombreVotes((int) voteRepository.countByElectionIdAndActifTrue(election.getId()));
        
        return dto;
    }
    
    // Obtenir les résultats d'une élection
    public Map<String, Object> getResultatsElection(Long electionId) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new ElectionNotFoundException("Élection non trouvée avec l'ID: " + electionId));
        
        // Obtenir toutes les candidatures validées pour cette élection
        List<com.example.backend_Vote.entity.Candidature> candidatures = candidatureRepository
                .findByElectionIdAndStatutAndActifTrue(electionId, com.example.backend_Vote.entity.StatutCandidature.VALIDEE);
        
        // Calculer les résultats pour chaque candidat
        List<Map<String, Object>> resultatsCandidats = candidatures.stream()
                .map(candidature -> {
                    Map<String, Object> resultat = new java.util.HashMap<>();
                    resultat.put("candidatId", candidature.getCandidat().getId());
                    resultat.put("nomCandidat", candidature.getCandidat().getNom());
                    resultat.put("prenomCandidat", candidature.getCandidat().getPrenom());
                    resultat.put("emailCandidat", candidature.getCandidat().getEmail());
                    resultat.put("photoUrl", candidature.getPhotoUrl());
                    resultat.put("bio", candidature.getBio());
                    resultat.put("programme", candidature.getProgramme());
                    
                    // Compter les votes pour ce candidat
                    long nombreVotes = voteRepository.countByCandidatureIdAndActifTrue(candidature.getId());
                    resultat.put("nombreVotes", nombreVotes);
                    
                    return resultat;
                })
                .collect(Collectors.toList());
        
        // Calculer les statistiques globales
        long totalVotes = voteRepository.countByElectionIdAndActifTrue(electionId);
        long totalCandidats = candidatures.size();
        
        Map<String, Object> resultats = new java.util.HashMap<>();
        resultats.put("electionId", electionId);
        resultats.put("titreElection", election.getTitre());
        resultats.put("statutElection", election.getStatut());
        resultats.put("totalVotes", totalVotes);
        resultats.put("totalCandidats", totalCandidats);
        resultats.put("resultatsCandidats", resultatsCandidats);
        
        return resultats;
    }
}





