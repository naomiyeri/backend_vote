# Système d'Éligibilité pour les Élections

## Vue d'ensemble

Ce système implémente un mécanisme complet de gestion de l'éligibilité des étudiants aux élections, avec deux types d'élections distincts :

1. **Élections Globales (GLE)** : Élection du délégué général - tous les étudiants avec un matricule valide dans une fourchette d'année sont éligibles
2. **Élections de Filière** : Élection du président de filière - seuls les étudiants inscrits dans cette filière et dans la fourchette d'année peuvent voter

## Architecture du Système

### 1. Modèle de Données

#### Entité `ProfilEtudiant`
- `id` : Identifiant unique
- `utilisateur_id` : Référence vers l'utilisateur (unique)
- `matricule` : Numéro matricule de l'étudiant (unique)
- `filiere_id` : Référence vers la filière
- `annee_entree` : Année d'entrée de l'étudiant
- `promotion` : Promotion de l'étudiant (ex: "2023-2024")
- `profil_complete` : Indique si le profil est complet

#### Entité `Election` (modifiée)
- `type_election` : Type d'élection (GLOBALE ou FILIERE)
- `filiere_id` : Filière concernée (pour les élections de filière)
- `annee_min` : Année minimum pour l'éligibilité
- `annee_max` : Année maximum pour l'éligibilité

#### Enum `TypeElection`
- `GLOBALE` : Élection du délégué général
- `FILIERE` : Élection du président de filière

### 2. Contrôles de Sécurité

#### Vérifications lors du Vote
1. **Rôle utilisateur** : Seuls les étudiants peuvent voter
2. **Profil complet** : L'étudiant doit avoir un profil étudiant complet
3. **Éligibilité** : Vérification selon le type d'élection :
   - **Élection globale** : Vérification de la fourchette d'années
   - **Élection de filière** : Vérification de la filière ET de la fourchette d'années
4. **Vote unique** : Un étudiant ne peut voter qu'une seule fois par élection
5. **Candidature valide** : Le vote ne peut être effectué que pour des candidatures validées

#### Protection contre les Votes Multiples
- Matricule unique par étudiant
- Vérification de l'unicité du vote par élection
- Traçabilité des votes (IP, User-Agent, timestamp)

### 3. API Endpoints

#### Gestion des Profils Étudiants
- `POST /api/profil-etudiant` : Créer/mettre à jour le profil étudiant
- `GET /api/profil-etudiant/mon-profil` : Obtenir son profil étudiant
- `GET /api/profil-etudiant/profil-complet` : Vérifier si le profil est complet
- `GET /api/profil-etudiant/tous` : Obtenir tous les profils (admin)
- `GET /api/profil-etudiant/{utilisateurId}` : Obtenir un profil spécifique (admin)

#### Gestion des Filières
- `GET /api/filieres` : Obtenir toutes les filières actives
- `GET /api/filieres/{id}` : Obtenir une filière spécifique
- `POST /api/filieres` : Créer une filière (admin)
- `PUT /api/filieres/{id}` : Mettre à jour une filière (admin)
- `DELETE /api/filieres/{id}` : Supprimer une filière (admin)

#### Élections avec Éligibilité
- `GET /api/elections/avec-eligibilite` : Obtenir toutes les élections avec informations d'éligibilité
- `GET /api/elections/{id}/avec-eligibilite` : Obtenir une élection avec informations d'éligibilité
- `GET /api/elections/en-cours/avec-eligibilite` : Obtenir les élections en cours avec éligibilité
- `GET /api/elections/{id}/eligibilite` : Vérifier l'éligibilité pour une élection
- `GET /api/elections/{id}/raison-non-eligibilite` : Obtenir la raison de non-éligibilité

#### Statistiques
- `GET /api/statistiques/election/{electionId}/eligibilite` : Statistiques d'éligibilité pour une élection
- `GET /api/statistiques/globales` : Statistiques globales du système
- `GET /api/statistiques/par-filiere` : Statistiques par filière

### 4. Processus de Vote

#### Pour un Étudiant
1. **Connexion** : L'étudiant se connecte avec ses identifiants
2. **Vérification du profil** : Si le profil n'est pas complet, redirection vers la page de complétion
3. **Affichage des élections** : Toutes les élections sont affichées avec :
   - Indication de l'éligibilité
   - Raison de non-éligibilité si applicable
   - Statut du vote (a déjà voté ou non)
4. **Vote** : Si éligible, l'étudiant peut voter pour une candidature validée

#### Pour un Administrateur
- Accès à toutes les élections
- Possibilité de créer des élections avec restrictions d'éligibilité
- Accès aux statistiques détaillées
- Gestion des profils étudiants et des filières

### 5. Messages d'Erreur et Feedback

#### Messages d'Éligibilité
- "Profil étudiant incomplet. Veuillez compléter vos informations (matricule, filière, année)"
- "Vous n'êtes pas éligible : année d'entrée antérieure à [année]"
- "Vous n'êtes pas éligible : année d'entrée postérieure à [année]"
- "Vous n'êtes pas éligible : cette élection est réservée aux étudiants de la filière [nom]"
- "Seuls les étudiants peuvent voter"

#### Validation des Données
- Matricule unique
- Filière existante
- Année d'entrée dans une plage raisonnable (2000-2030)
- Fourchette d'années cohérente (année min ≤ année max)

### 6. Sécurité et Intégrité

#### Contrôles d'Intégrité
- Matricule unique par étudiant
- Vote unique par étudiant par élection
- Validation des candidatures avant vote
- Traçabilité complète des votes

#### Protection contre la Fraude
- Vérification de l'éligibilité à chaque vote
- Contrôle des rôles utilisateur
- Validation des données d'entrée
- Logs de sécurité

### 7. Utilisation

#### Création d'une Élection
```json
{
  "titre": "Élection Président GLE 2024",
  "description": "Élection du président de la filière Génie Logiciel",
  "typeElection": "FILIERE",
  "filiereId": 1,
  "anneeMin": 2020,
  "anneeMax": 2024,
  "dateDebut": "2024-01-15T08:00:00",
  "dateFin": "2024-01-16T18:00:00"
}
```

#### Création d'un Profil Étudiant
```json
{
  "matricule": "2020GLE001",
  "filiereId": 1,
  "anneeEntree": 2020,
  "promotion": "2020-2024"
}
```

### 8. Avantages du Système

1. **Transparence** : Les étudiants voient toutes les élections avec les raisons de leur éligibilité
2. **Sécurité** : Contrôles stricts pour éviter les votes multiples et la fraude
3. **Flexibilité** : Support des deux types d'élections avec restrictions configurables
4. **Traçabilité** : Historique complet des votes et des actions
5. **Statistiques** : Données détaillées pour l'analyse et le suivi

Ce système garantit l'intégrité du processus électoral tout en offrant une expérience utilisateur claire et transparente.









