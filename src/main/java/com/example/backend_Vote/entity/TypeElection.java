package com.example.backend_Vote.entity;

public enum TypeElection {
    GLOBALE("Élection du délégué général", "Tous les étudiants avec un matricule valide dans une fourchette d'année sont éligibles"),
    FILIERE("Élection du président de filière", "Seuls les étudiants inscrits dans cette filière et dans la fourchette d'année peuvent voter");

    private final String titre;
    private final String description;

    TypeElection(String titre, String description) {
        this.titre = titre;
        this.description = description;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }
}









