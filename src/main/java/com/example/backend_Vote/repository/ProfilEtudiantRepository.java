package com.example.backend_Vote.repository;

import com.example.backend_Vote.entity.ProfilEtudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfilEtudiantRepository extends JpaRepository<ProfilEtudiant, Long> {
    
    Optional<ProfilEtudiant> findByUtilisateurId(Long utilisateurId);
    
    Optional<ProfilEtudiant> findByMatricule(String matricule);
    
    boolean existsByMatricule(String matricule);
    
    @Query("SELECT pe FROM ProfilEtudiant pe WHERE pe.filiere.id = :filiereId AND pe.anneeEntree BETWEEN :anneeMin AND :anneeMax")
    List<ProfilEtudiant> findByFiliereAndAnneeRange(@Param("filiereId") Long filiereId, 
                                                   @Param("anneeMin") Integer anneeMin, 
                                                   @Param("anneeMax") Integer anneeMax);
    
    @Query("SELECT pe FROM ProfilEtudiant pe WHERE pe.anneeEntree BETWEEN :anneeMin AND :anneeMax")
    List<ProfilEtudiant> findByAnneeRange(@Param("anneeMin") Integer anneeMin, 
                                         @Param("anneeMax") Integer anneeMax);
    
    @Query("SELECT COUNT(pe) FROM ProfilEtudiant pe WHERE pe.filiere.id = :filiereId AND pe.anneeEntree BETWEEN :anneeMin AND :anneeMax")
    long countByFiliereAndAnneeRange(@Param("filiereId") Long filiereId, 
                                    @Param("anneeMin") Integer anneeMin, 
                                    @Param("anneeMax") Integer anneeMax);
    
    @Query("SELECT COUNT(pe) FROM ProfilEtudiant pe WHERE pe.anneeEntree BETWEEN :anneeMin AND :anneeMax")
    long countByAnneeRange(@Param("anneeMin") Integer anneeMin, 
                          @Param("anneeMax") Integer anneeMax);
}









