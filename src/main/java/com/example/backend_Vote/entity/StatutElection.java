package com.example.backend_Vote.entity;

public enum StatutElection {
    BROUILLON,                  // Élection en cours de création par l'admin
    CANDIDATURES_OUVERTES,      // Les candidats peuvent postuler
    CANDIDATURES_FERMEES,       // Les candidatures sont fermées, en attente de validation
    EN_COURS,                   // L'élection est en cours, les électeurs peuvent voter
    TERMINEE,                   // L'élection est terminée
    ANNULEE                     // L'élection a été annulée
}
