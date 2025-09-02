package com.example.backend_Vote.repository;

import com.example.backend_Vote.entity.Utilisateur;
import com.example.backend_Vote.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByNom(String nom);

    Optional<Utilisateur> findByEmail(String email);

    // Vérifier si un email existe déjà
    boolean existsByEmail(String email);

    // Trouver des utilisateurs par rôle
    List<Utilisateur> findByRole(Role role);

    // Trouver des utilisateurs actifs
    List<Utilisateur> findByActifTrue();

    // Trouver des utilisateurs par rôle et statut actif
    List<Utilisateur> findByRoleAndActifTrue(Role role);

    // Requête native corrigée pour les utilisateurs actifs
    @Query(value = "SELECT * FROM utilisateur WHERE actif = true", nativeQuery = true)
    List<Utilisateur> findAllActiveUsers();

    // Trouver des utilisateurs par nom ou prénom (recherche)
    @Query("SELECT u FROM Utilisateur u WHERE u.actif = true AND (LOWER(u.nom) LIKE LOWER(CONCAT('%', :recherche, '%')) OR LOWER(u.prenom) LIKE LOWER(CONCAT('%', :recherche, '%')))")
    List<Utilisateur> findByNomOrPrenomContainingIgnoreCase(String recherche);

    // Trouver un utilisateur par token de validation
    Optional<Utilisateur> findByTokenValidation(String tokenValidation);
}
