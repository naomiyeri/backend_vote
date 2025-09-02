# Documentation API - Système de Vote avec Éligibilité

## Vue d'ensemble

Ce document décrit les API REST pour le système de vote électronique avec gestion de l'éligibilité. Le système permet aux administrateurs de créer et gérer des élections avec restrictions d'éligibilité, aux étudiants de compléter leurs profils, et aux électeurs éligibles de voter.

## Types d'Élections

Le système supporte deux types d'élections :

1. **Élections Globales (GLE)** : Élection du délégué général - tous les étudiants avec un matricule valide dans une fourchette d'année sont éligibles
2. **Élections de Filière** : Élection du président de filière - seuls les étudiants inscrits dans cette filière et dans la fourchette d'année peuvent voter

## Authentification

Toutes les API nécessitent une authentification JWT. Incluez le token dans l'en-tête `Authorization` :
```
Authorization: Bearer <votre_token_jwt>
```

## Endpoints des Profils Étudiants

### 1. Créer ou mettre à jour le profil étudiant
```
POST /api/profil-etudiant
```

**Corps de la requête :**
```json
{
  "matricule": "2020GLE001",
  "filiereId": 1,
  "anneeEntree": 2020,
  "promotion": "2020-2024"
}
```

**Réponse :**
```json
{
  "id": 1,
  "matricule": "2020GLE001",
  "filiereId": 1,
  "anneeEntree": 2020,
  "promotion": "2020-2024",
  "profilComplete": true,
  "nomFiliere": "Génie Logiciel",
  "codeFiliere": "GLE"
}
```

### 2. Obtenir son profil étudiant
```
GET /api/profil-etudiant/mon-profil
```

### 3. Vérifier si le profil est complet
```
GET /api/profil-etudiant/profil-complet
```

**Réponse :**
```json
true
```

### 4. Obtenir tous les profils (Admin seulement)
```
GET /api/profil-etudiant/tous
```

### 5. Obtenir un profil spécifique (Admin seulement)
```
GET /api/profil-etudiant/{utilisateurId}
```

## Endpoints des Filières

### 1. Obtenir toutes les filières actives
```
GET /api/filieres
```

**Réponse :**
```json
[
  {
    "id": 1,
    "nom": "Génie Logiciel",
    "description": "Formation en développement logiciel et applications",
    "code": "GLE",
    "status": true
  }
]
```

### 2. Obtenir une filière spécifique
```
GET /api/filieres/{id}
```

### 3. Créer une filière (Admin seulement)
```
POST /api/filieres
```

**Corps de la requête :**
```json
{
  "nom": "Nouvelle Filière",
  "description": "Description de la nouvelle filière",
  "code": "NFI"
}
```

### 4. Mettre à jour une filière (Admin seulement)
```
PUT /api/filieres/{id}
```

### 5. Supprimer une filière (Admin seulement)
```
DELETE /api/filieres/{id}
```

## Endpoints des Élections

### 1. Créer une élection (Admin seulement)
```
POST /api/elections
```

**Corps de la requête :**
```json
{
  "titre": "Élection Président GLE 2024",
  "description": "Élection du président de la filière Génie Logiciel",
  "typeElection": "FILIERE",
  "filiereId": 1,
  "anneeMin": 2020,
  "anneeMax": 2024,
  "dateDebut": "2024-01-15T08:00:00",
  "dateFin": "2024-01-16T18:00:00",
  "regles": "Un seul vote par étudiant de la filière GLE",
  "maxCandidats": 5
}
```

**Réponse :**
```json
{
  "id": 1,
  "titre": "Élection Président GLE 2024",
  "description": "Élection du président de la filière Génie Logiciel",
  "typeElection": "FILIERE",
  "dateDebut": "2024-01-15T08:00:00",
  "dateFin": "2024-01-16T18:00:00",
  "regles": "Un seul vote par étudiant de la filière GLE",
  "statut": "BROUILLON",
  "maxCandidats": 5,
  "actif": true,
  "dateCreation": "2024-01-10T14:30:00",
  "dateModification": "2024-01-10T14:30:00",
  "filiereId": 1,
  "nomFiliere": "Génie Logiciel",
  "anneeMin": 2020,
  "anneeMax": 2024,
  "peutVoter": false,
  "raisonNonEligibilite": "Seuls les étudiants peuvent voter",
  "aVote": false,
  "nombreCandidats": 0,
  "nombreVotes": 0
}
```

### 2. Obtenir toutes les élections
```
GET /api/elections
```

### 3. Obtenir toutes les élections avec informations d'éligibilité
```
GET /api/elections/avec-eligibilite
```

**Réponse :**
```json
[
  {
    "id": 1,
    "titre": "Élection Président GLE 2024",
    "typeElection": "FILIERE",
    "filiereId": 1,
    "nomFiliere": "Génie Logiciel",
    "anneeMin": 2020,
    "anneeMax": 2024,
    "peutVoter": true,
    "raisonNonEligibilite": null,
    "aVote": false,
    "nombreCandidats": 3,
    "nombreVotes": 45
  }
]
```

### 4. Obtenir une élection par ID
```
GET /api/elections/{id}
```

### 5. Obtenir une élection avec informations d'éligibilité
```
GET /api/elections/{id}/avec-eligibilite
```

### 6. Obtenir les élections en cours
```
GET /api/elections/en-cours
```

### 7. Obtenir les élections en cours avec informations d'éligibilité
```
GET /api/elections/en-cours/avec-eligibilite
```

### 8. Vérifier l'éligibilité pour une élection
```
GET /api/elections/{id}/eligibilite
```

**Réponse :**
```json
true
```

### 9. Obtenir la raison de non-éligibilité
```
GET /api/elections/{id}/raison-non-eligibilite
```

**Réponse :**
```json
"Vous n'êtes pas éligible : cette élection est réservée aux étudiants de la filière Génie Logiciel"
```

### 10. Obtenir les élections où les candidatures sont ouvertes
```
GET /api/elections/candidatures-ouvertes
```

### 11. Mettre à jour le statut d'une élection (Admin seulement)
```
PUT /api/elections/{id}/statut?statut=CANDIDATURES_OUVERTES
```

**Statuts possibles :**
- `BROUILLON` : Élection en cours de création
- `CANDIDATURES_OUVERTES` : Les candidats peuvent postuler
- `CANDIDATURES_FERMEES` : Les candidatures sont fermées
- `EN_COURS` : L'élection est en cours, les électeurs peuvent voter
- `TERMINEE` : L'élection est terminée
- `ANNULEE` : L'élection a été annulée

### 12. Supprimer une élection (Admin seulement)
```
DELETE /api/elections/{id}
```

## Endpoints des Statistiques

### 1. Statistiques d'éligibilité pour une élection (Admin seulement)
```
GET /api/statistiques/election/{electionId}/eligibilite
```

**Réponse :**
```json
{
  "typeElection": "FILIERE",
  "filiere": "Génie Logiciel",
  "totalEligibles": 150,
  "totalVotes": 120,
  "tauxParticipation": 80.0,
  "anneeMin": 2020,
  "anneeMax": 2024
}
```

### 2. Statistiques globales du système (Admin seulement)
```
GET /api/statistiques/globales
```

**Réponse :**
```json
{
  "totalEtudiants": 500,
  "totalElections": 3,
  "totalVotes": 450
}
```

### 3. Statistiques par filière (Admin seulement)
```
GET /api/statistiques/par-filiere
```

## Endpoints des Candidatures

### 1. Soumettre une candidature
```
POST /api/candidatures
```

**Corps de la requête :**
```json
{
  "electionId": 1,
  "motivation": "Je souhaite représenter les étudiants de ma filière",
  "programme": "Améliorer la communication entre étudiants et administration"
}
```

**Réponse :**
```json
{
  "id": 1,
  "electionId": 1,
  "candidatId": 123,
  "motivation": "Je souhaite représenter les étudiants de ma filière",
  "programme": "Améliorer la communication entre étudiants et administration",
  "statut": "EN_ATTENTE",
  "dateSoumission": "2024-01-10T15:30:00",
  "nomCandidat": "Dupont",
  "prenomCandidat": "Jean"
}
```

### 2. Obtenir toutes les candidatures d'une élection
```
GET /api/candidatures/election/{electionId}
```

### 3. Obtenir une candidature par ID
```
GET /api/candidatures/{id}
```

### 4. Valider une candidature (Admin seulement)
```
PUT /api/candidatures/{id}/valider
```

### 5. Rejeter une candidature (Admin seulement)
```
PUT /api/candidatures/{id}/rejeter
```

## Endpoints des Votes

### 1. Voter pour une candidature
```
POST /api/votes
```

**Corps de la requête :**
```json
{
  "electionId": 1,
  "candidatureId": 1
}
```

**Réponse :**
```json
{
  "id": 1,
  "electionId": 1,
  "electeurId": 456,
  "candidatureId": 1,
  "nomElecteur": "Martin",
  "prenomElecteur": "Marie",
  "nomCandidat": "Dupont",
  "prenomCandidat": "Jean",
  "dateVote": "2024-01-15T10:30:00",
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0...",
  "actif": true
}
```

### 2. Obtenir les votes d'une élection (Admin seulement)
```
GET /api/votes/election/{electionId}
```

### 3. Obtenir ses propres votes
```
GET /api/votes/mes-votes
```

### 4. Vérifier si on a voté pour une élection
```
GET /api/votes/a-vote/{electionId}
```

**Réponse :**
```json
true
```

### 5. Obtenir les statistiques de vote (Admin seulement)
```
GET /api/votes/statistiques/{electionId}
```

## Codes d'Erreur

### Messages d'Éligibilité
- `"Profil étudiant incomplet. Veuillez compléter vos informations (matricule, filière, année)"`
- `"Vous n'êtes pas éligible : année d'entrée antérieure à [année]"`
- `"Vous n'êtes pas éligible : année d'entrée postérieure à [année]"`
- `"Vous n'êtes pas éligible : cette élection est réservée aux étudiants de la filière [nom]"`
- `"Seuls les étudiants peuvent voter"`

### Erreurs de Validation
- `"Ce matricule est déjà utilisé"`
- `"Filière non trouvée"`
- `"L'année minimum doit être inférieure à l'année maximum"`
- `"La filière est obligatoire pour une élection de filière"`

## Processus de Vote

### Pour un Étudiant
1. **Connexion** : L'étudiant se connecte avec ses identifiants
2. **Vérification du profil** : Si le profil n'est pas complet, redirection vers la page de complétion
3. **Affichage des élections** : Toutes les élections sont affichées avec :
   - Indication de l'éligibilité
   - Raison de non-éligibilité si applicable
   - Statut du vote (a déjà voté ou non)
4. **Vote** : Si éligible, l'étudiant peut voter pour une candidature validée

### Pour un Administrateur
- Accès à toutes les élections
- Possibilité de créer des élections avec restrictions d'éligibilité
- Accès aux statistiques détaillées
- Gestion des profils étudiants et des filières

## Sécurité

### Contrôles d'Intégrité
- Matricule unique par étudiant
- Vote unique par étudiant par élection
- Validation des candidatures avant vote
- Traçabilité complète des votes

### Protection contre la Fraude
- Vérification de l'éligibilité à chaque vote
- Contrôle des rôles utilisateur
- Validation des données d'entrée
- Logs de sécurité





