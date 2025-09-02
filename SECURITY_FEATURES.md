# Fonctionnalités de Sécurité Implémentées

## Vue d'ensemble
Ce document décrit les fonctionnalités de sécurité implémentées dans le système de vote backend.

## 1. Authentification et Inscription

### Champs requis pour l'inscription
- **Nom** : 2-50 caractères, lettres, espaces, tirets et apostrophes uniquement
- **Prénom** : 2-50 caractères, lettres, espaces, tirets et apostrophes uniquement
- **Email** : Format email valide, unique dans la base de données
- **Mot de passe** : Complexité élevée requise
- **Rôle** : ADMIN ou ELECTEUR (par défaut : ELECTEUR)

### Validation des mots de passe complexes
Le mot de passe doit contenir au minimum :
- 8 caractères minimum, 128 maximum
- Au moins une lettre minuscule
- Au moins une lettre majuscule
- Au moins un chiffre
- Au moins un caractère spécial (@$!%*?&)

## 2. Protection contre les attaques par force brute

### Limitation des tentatives de connexion
- **Maximum 5 tentatives** de connexion échouées
- **Verrouillage automatique** du compte pendant 15 minutes
- **Déverrouillage automatique** après expiration du délai
- **Réinitialisation** des tentatives après connexion réussie

### Gestion des comptes verrouillés
- Vérification automatique du statut de verrouillage
- Messages d'erreur informatifs avec temps restant
- Logs de sécurité pour audit

## 3. Gestion des rôles et permissions

### Rôles définis
- **ADMIN** : Accès complet à toutes les fonctionnalités
  - Gestion des utilisateurs
  - Création et gestion des élections
  - Accès aux résultats
- **ELECTEUR** : Accès limité
  - Participation aux votes
  - Consultation des élections actives

### Vérification des rôles
- Contrôle d'accès basé sur les rôles (RBAC)
- Annotations `@PreAuthorize` sur les contrôleurs
- Vérification à chaque accès aux ressources sensibles

## 4. Sécurité JWT

### Configuration des tokens
- **Secret JWT** configurable via variable d'environnement
- **Expiration** : 24 heures par défaut
- **Hachage BCrypt** avec force 12 pour les mots de passe

### Gestion des sessions
- Sessions stateless (pas de stockage côté serveur)
- Tokens JWT avec informations utilisateur
- Validation automatique des tokens

## 5. Protection CSRF

### Configuration CSRF
- **Activée par défaut** pour tous les endpoints
- **Tokens CSRF** stockés dans les cookies
- **Exclusion** des endpoints d'authentification

### Headers de sécurité
- Configuration CORS sécurisée
- Headers HTTP sécurisés
- Protection contre les attaques XSS

## 6. Validation et audit

### Validation des données
- Validation Bean Validation sur tous les DTOs
- Messages d'erreur en français
- Validation côté serveur et côté client

### Audit automatique
- **Horodatage** automatique des entités
- **Date de création** et **date de modification**
- **Statut actif/inactif** des utilisateurs

## 7. Configuration HTTPS (Production)

### Paramètres de sécurité
- Configuration SSL/TLS pour HTTPS
- Cookies sécurisés en production
- Headers de sécurité HTTP

### Variables d'environnement
```bash
# Clé secrète JWT (à changer en production)
JWT_SECRET=your-super-secret-jwt-key-change-in-production

# Configuration SSL (production)
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your-keystore-password
```

## 8. Endpoints sécurisés

### Endpoints publics
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion
- `GET /api/auth/status` - Statut du service

### Endpoints protégés
- `GET /api/utilisateurs/**` - Gestion utilisateurs (ADMIN)
- `GET /api/votes/**` - Votes (ADMIN, ELECTEUR)
- `GET /api/elections/**` - Élections (ADMIN, ELECTEUR)

## 9. Monitoring et logs

### Logs de sécurité
- Logs détaillés des tentatives de connexion
- Logs des actions d'administration
- Logs des erreurs de sécurité

### Endpoints de monitoring
- `/actuator/health` - Santé de l'application
- `/actuator/info` - Informations système
- `/actuator/metrics` - Métriques de performance

## 10. Recommandations de déploiement

### Sécurité en production
1. **Changer la clé JWT** par une clé forte
2. **Activer HTTPS** avec certificat SSL valide
3. **Configurer un firewall** approprié
4. **Mettre en place un monitoring** de sécurité
5. **Sauvegarder régulièrement** la base de données

### Variables d'environnement critiques
```bash
JWT_SECRET=your-very-long-and-random-secret-key
DB_PASSWORD=your-database-password
SSL_KEYSTORE_PASSWORD=your-ssl-keystore-password
```

## Tests de sécurité

### Tests recommandés
- Test de force brute sur l'endpoint de connexion
- Test de validation des mots de passe
- Test des permissions par rôle
- Test de la protection CSRF
- Test de la validation des données

### Outils de test
- OWASP ZAP pour les tests de sécurité
- Burp Suite pour les tests d'intrusion
- Tests unitaires pour la validation des règles métier

