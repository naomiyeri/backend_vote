package com.example.backend_Vote.entity;

public enum Role {
    ADMIN,      // Administrateur - peut créer des élections, gérer les utilisateurs, voir les résultats
    ETUDIANT,   // Étudiant - peut voter dans les élections où il est éligible
    CANDIDAT    // Candidat - étudiant qui a postulé à une élection (rôle supplémentaire)
}
