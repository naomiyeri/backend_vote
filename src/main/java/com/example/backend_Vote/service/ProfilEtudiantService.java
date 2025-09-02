package com.example.backend_Vote.service;

import com.example.backend_Vote.dto.ProfilEtudiantDto;
import com.example.backend_Vote.entity.Filiere;
import com.example.backend_Vote.entity.ProfilEtudiant;
import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.exception.EmailAlreadyExistsException;
import com.example.backend_Vote.repository.FiliereRepository;
import com.example.backend_Vote.repository.ProfilEtudiantRepository;
import com.example.backend_Vote.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProfilEtudiantService {

    @Autowired
    private ProfilEtudiantRepository profilEtudiantRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private FiliereRepository filiereRepository;

    public ProfilEtudiantDto creerProfilEtudiant(Long utilisateurId, ProfilEtudiantDto profilDto) {
        // Vérifier que l'utilisateur existe et est un étudiant
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (utilisateur.getRole() != com.example.backend_Vote.entity.Role.ETUDIANT) {
            throw new RuntimeException("Seuls les étudiants peuvent avoir un profil étudiant");
        }

        // Vérifier que le matricule n'existe pas déjà
        if (profilEtudiantRepository.existsByMatricule(profilDto.getMatricule())) {
            throw new RuntimeException("Ce matricule est déjà utilisé");
        }

        // Vérifier que la filière existe
        Filiere filiere = filiereRepository.findById(profilDto.getFiliereId())
                .orElseThrow(() -> new RuntimeException("Filière non trouvée"));

        // Créer le profil étudiant
        ProfilEtudiant profilEtudiant = new ProfilEtudiant();
        profilEtudiant.setUtilisateur(utilisateur);
        profilEtudiant.setMatricule(profilDto.getMatricule());
        profilEtudiant.setFiliere(filiere);
        profilEtudiant.setAnneeEntree(profilDto.getAnneeEntree());
        profilEtudiant.setPromotion(profilDto.getPromotion());
        profilEtudiant.marquerCommeComplet();

        ProfilEtudiant savedProfil = profilEtudiantRepository.save(profilEtudiant);
        return convertirEnDto(savedProfil);
    }

    public ProfilEtudiantDto mettreAJourProfilEtudiant(Long utilisateurId, ProfilEtudiantDto profilDto) {
        ProfilEtudiant profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Profil étudiant non trouvé"));

        // Vérifier que le matricule n'existe pas déjà (sauf pour cet utilisateur)
        if (!profilEtudiant.getMatricule().equals(profilDto.getMatricule()) &&
            profilEtudiantRepository.existsByMatricule(profilDto.getMatricule())) {
            throw new RuntimeException("Ce matricule est déjà utilisé");
        }

        // Vérifier que la filière existe
        Filiere filiere = filiereRepository.findById(profilDto.getFiliereId())
                .orElseThrow(() -> new RuntimeException("Filière non trouvée"));

        // Mettre à jour le profil
        profilEtudiant.setMatricule(profilDto.getMatricule());
        profilEtudiant.setFiliere(filiere);
        profilEtudiant.setAnneeEntree(profilDto.getAnneeEntree());
        profilEtudiant.setPromotion(profilDto.getPromotion());
        profilEtudiant.marquerCommeComplet();

        ProfilEtudiant savedProfil = profilEtudiantRepository.save(profilEtudiant);
        return convertirEnDto(savedProfil);
    }

    public ProfilEtudiantDto obtenirProfilEtudiant(Long utilisateurId) {
        ProfilEtudiant profilEtudiant = profilEtudiantRepository.findByUtilisateurId(utilisateurId)
                .orElse(null);

        if (profilEtudiant == null) {
            return null;
        }

        return convertirEnDto(profilEtudiant);
    }

    public boolean aProfilComplet(Long utilisateurId) {
        Optional<ProfilEtudiant> profilOpt = profilEtudiantRepository.findByUtilisateurId(utilisateurId);
        return profilOpt.map(ProfilEtudiant::estProfilComplet).orElse(false);
    }

    public List<ProfilEtudiantDto> obtenirTousLesProfils() {
        List<ProfilEtudiant> profils = profilEtudiantRepository.findAll();
        return profils.stream()
                .map(this::convertirEnDto)
                .collect(Collectors.toList());
    }

    public long compterEtudiantsEligibles(Long filiereId, Integer anneeMin, Integer anneeMax) {
        if (filiereId != null) {
            return profilEtudiantRepository.countByFiliereAndAnneeRange(filiereId, anneeMin, anneeMax);
        } else {
            return profilEtudiantRepository.countByAnneeRange(anneeMin, anneeMax);
        }
    }

    private ProfilEtudiantDto convertirEnDto(ProfilEtudiant profilEtudiant) {
        ProfilEtudiantDto dto = new ProfilEtudiantDto();
        dto.setId(profilEtudiant.getId());
        dto.setMatricule(profilEtudiant.getMatricule());
        dto.setFiliereId(profilEtudiant.getFiliere().getId());
        dto.setAnneeEntree(profilEtudiant.getAnneeEntree());
        dto.setPromotion(profilEtudiant.getPromotion());
        dto.setProfilComplete(profilEtudiant.getProfilComplete());
        
        // Informations de la filière
        dto.setNomFiliere(profilEtudiant.getFiliere().getNom());
        dto.setCodeFiliere(profilEtudiant.getFiliere().getCode());
        
        return dto;
    }
}









