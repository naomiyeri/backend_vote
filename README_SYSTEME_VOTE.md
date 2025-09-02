# Système de Vote Électronique

## Vue d'ensemble

Ce projet implémente un système de vote électronique complet avec Spring Boot. Il permet aux administrateurs de créer et gérer des élections, aux utilisateurs de soumettre des candidatures, et aux électeurs de voter de manière sécurisée.

## Fonctionnalités

### 🗳️ Gestion des Élections
- **Création d'élections** : Les administrateurs peuvent créer des élections avec titre, description, dates et règles
- **Gestion des statuts** : Brouillon → Candidatures ouvertes → Candidatures fermées → En cours → Terminée
- **Configuration** : Nombre maximum de candidats, règles spécifiques

### 👥 Gestion des Candidatures
- **Soumission** : Les utilisateurs peuvent soumettre des candidatures avec photo, bio et programme
- **Validation** : Les administrateurs valident ou rejettent les candidatures
- **Suivi** : Statuts en attente, validée, rejetée

### 🗳️ Système de Vote
- **Vote unique** : Un seul vote par électeur par élection
- **Sécurité** : Authentification JWT, enregistrement IP et User-Agent
- **Statistiques** : Résultats en temps réel, statistiques détaillées

### 🔐 Sécurité
- **Authentification JWT** : Tokens sécurisés pour l'accès
- **Rôles** : ADMIN et ELECTEUR avec permissions distinctes
- **Protection** : Contre les votes multiples, accès non autorisés

## Architecture

### Entités Principales

1. **Election** : Gère les élections avec leurs statuts et configurations
2. **Candidature** : Gère les candidatures des utilisateurs
3. **Vote** : Enregistre les votes des électeurs
4. **Utilisateur** : Gère les comptes utilisateurs et leurs rôles

### Couches de l'Application

- **Controllers** : API REST pour l'interaction client
- **Services** : Logique métier et validation
- **Repositories** : Accès aux données
- **Entities** : Modèles de données JPA
- **DTOs** : Transfert de données entre couches

## Installation et Configuration

### Prérequis
- Java 21+
- Maven 3.6+
- Base de données (H2 par défaut, configurable)

### Installation

1. **Cloner le projet**
   ```bash
   git clone <repository-url>
   cd backend_Vote
   ```

2. **Configuration de la base de données**
   ```properties
   # application.properties
   spring.datasource.url=jdbc:h2:mem:testdb
   spring.datasource.driverClassName=org.h2.Driver
   spring.datasource.username=sa
   spring.datasource.password=
   spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
   ```

3. **Compilation et démarrage**
   ```bash
   mvn clean compile
   mvn spring-boot:run
   ```

4. **Accès à l'application**
   - API : http://localhost:8080
   - H2 Console : http://localhost:8080/h2-console

## Utilisation

### Workflow Typique d'une Élection

1. **Création de l'élection** (Admin)
   ```bash
   POST /api/elections
   {
     "titre": "Élection du BDE 2024",
     "description": "Élection du Bureau des Étudiants",
     "dateDebut": "2024-01-15T09:00:00",
     "dateFin": "2024-01-15T18:00:00",
     "regles": "Un seul vote par étudiant",
     "maxCandidats": 10
   }
   ```

2. **Ouverture des candidatures** (Admin)
   ```bash
   PUT /api/elections/1/statut?statut=CANDIDATURES_OUVERTES
   ```

3. **Soumission de candidatures** (Utilisateurs)
   ```bash
   POST /api/candidatures
   {
     "electionId": 1,
     "photoUrl": "https://example.com/photo.jpg",
     "bio": "Étudiant en informatique",
     "programme": "Améliorer la vie étudiante"
   }
   ```

4. **Validation des candidatures** (Admin)
   ```bash
   PUT /api/candidatures/1/valider
   ```

5. **Ouverture du vote** (Admin)
   ```bash
   PUT /api/elections/1/statut?statut=EN_COURS
   ```

6. **Vote des électeurs**
   ```bash
   POST /api/votes
   {
     "electionId": 1,
     "candidatureId": 1
   }
   ```

7. **Consultation des résultats** (Admin)
   ```bash
   GET /api/votes/statistiques/1
   ```

### Authentification

Toutes les requêtes nécessitent un token JWT dans l'en-tête :
```
Authorization: Bearer <votre_token_jwt>
```

**Obtenir un token :**
```bash
POST /api/auth/login
{
  "email": "user@example.com",
  "motDePasse": "password123"
}
```

## API Endpoints

### Authentification
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion

### Élections
- `POST /api/elections` - Créer une élection (Admin)
- `GET /api/elections` - Liste des élections
- `GET /api/elections/{id}` - Détails d'une élection
- `PUT /api/elections/{id}/statut` - Modifier le statut (Admin)
- `DELETE /api/elections/{id}` - Supprimer une élection (Admin)

### Candidatures
- `POST /api/candidatures` - Soumettre une candidature
- `GET /api/candidatures/election/{id}` - Candidatures d'une élection
- `GET /api/candidatures/en-attente` - Candidatures en attente (Admin)
- `PUT /api/candidatures/{id}/valider` - Valider une candidature (Admin)
- `PUT /api/candidatures/{id}/rejeter` - Rejeter une candidature (Admin)

### Votes
- `POST /api/votes` - Voter
- `GET /api/votes/verifier/{electionId}` - Vérifier si l'utilisateur a voté
- `GET /api/votes/statistiques/{electionId}` - Statistiques (Admin)
- `GET /api/votes/total/{electionId}` - Nombre total de votes

## Tests

### Collection Postman
Importez le fichier `Test_API_Vote.postman_collection.json` dans Postman pour tester toutes les API.

### Variables d'environnement Postman
- `base_url` : http://localhost:8080
- `user_token` : Token JWT d'un utilisateur normal
- `admin_token` : Token JWT d'un administrateur

## Sécurité

### Rôles et Permissions

**ADMIN :**
- Créer, modifier, supprimer des élections
- Valider/rejeter des candidatures
- Voir toutes les statistiques
- Gérer les utilisateurs

**ELECTEUR :**
- Soumettre des candidatures
- Voter dans les élections ouvertes
- Voir ses propres votes

### Mesures de Sécurité

- **Authentification JWT** : Tokens sécurisés avec expiration
- **Validation des données** : Contrôle des entrées utilisateur
- **Gestion des erreurs** : Messages d'erreur appropriés
- **Audit** : Enregistrement des actions importantes
- **Protection contre les votes multiples** : Un seul vote par électeur

## Configuration Avancée

### Base de Données
Pour utiliser une base de données différente (PostgreSQL, MySQL, etc.) :

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/vote_db
spring.datasource.username=postgres
spring.datasource.password=password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/vote_db
spring.datasource.username=root
spring.datasource.password=password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

### JWT Configuration
```properties
jwt.secret=votre_secret_jwt_tres_securise
jwt.expiration=86400000
```

## Déploiement

### Docker
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/backend_Vote-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Variables d'environnement
- `SPRING_PROFILES_ACTIVE` : prod
- `DATABASE_URL` : URL de la base de données
- `JWT_SECRET` : Secret JWT

## Support et Maintenance

### Logs
Les logs sont configurés avec Logback et peuvent être consultés dans :
- Console (développement)
- Fichiers de logs (production)

### Monitoring
- Health check : `GET /actuator/health`
- Métriques : `GET /actuator/metrics`

## Contribution

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/AmazingFeature`)
3. Commit les changements (`git commit -m 'Add some AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

## Contact

Pour toute question ou support :
- Email : support@example.com
- Issues : GitHub Issues
- Documentation : `/docs` (si disponible)











