# Système de Validation par Email

## Vue d'ensemble

Le système de vote universitaire inclut maintenant un système de validation par email. Lorsqu'un utilisateur s'inscrit, il reçoit un email avec un lien de validation. Il doit cliquer sur ce lien pour valider son compte avant de pouvoir se connecter.

## Configuration

### 1. Configuration Email (Gmail)

Pour utiliser Gmail comme serveur SMTP, configurez les variables d'environnement :

```bash
# Windows
set MAIL_USERNAME=votre-email@gmail.com
set MAIL_PASSWORD=votre-mot-de-passe-application

# Linux/Mac
export MAIL_USERNAME=votre-email@gmail.com
export MAIL_PASSWORD=votre-mot-de-passe-application
```

**Important :** Pour Gmail, vous devez utiliser un "mot de passe d'application" et non votre mot de passe principal.

### 2. Configuration Alternative (Serveur SMTP Local)

Pour les tests, vous pouvez utiliser un serveur SMTP local comme MailHog ou MailDev :

```properties
spring.mail.host=localhost
spring.mail.port=1025
spring.mail.username=
spring.mail.password=
spring.mail.properties.mail.smtp.auth=false
```

## Flux d'utilisation

### 1. Inscription
```
POST /api/auth/register
{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@example.com",
  "password": "MotDePasse123!",
  "role": "ETUDIANT"
}
```

**Réponse :**
```json
{
  "message": "Inscription réussie. Veuillez vérifier votre email pour valider votre compte.",
  "emailValide": false,
  "utilisateur": {
    "id": 1,
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@example.com",
    "role": "ETUDIANT",
    "dateCreation": "2025-08-31T14:37:24.801906500"
  }
}
```

### 2. Email de validation

L'utilisateur reçoit un email contenant un lien comme :
```
http://localhost:8080/api/auth/validate?token=abc123-def456-ghi789
```

### 3. Validation de l'email

L'utilisateur clique sur le lien dans l'email :
```
GET /api/auth/validate?token=abc123-def456-ghi789
```

**Réponse :**
```json
{
  "message": "Email validé avec succès ! Vous pouvez maintenant vous connecter.",
  "success": true
}
```

### 4. Connexion

Une fois l'email validé, l'utilisateur peut se connecter :
```
POST /api/auth/login
{
  "email": "jean.dupont@example.com",
  "password": "MotDePasse123!"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "role": "ETUDIANT"
}
```

## Endpoints disponibles

### Inscription
- **POST** `/api/auth/register` - Inscription d'un nouvel utilisateur

### Validation
- **GET** `/api/auth/validate?token={token}` - Valider un email avec un token
- **POST** `/api/auth/resend-validation` - Renvoyer un email de validation

### Connexion
- **POST** `/api/auth/login` - Connexion d'un utilisateur

## Gestion des erreurs

### Email non validé
Si un utilisateur tente de se connecter sans avoir validé son email :
```json
{
  "error": "Votre email n'est pas encore validé. Veuillez vérifier votre boîte mail et cliquer sur le lien de validation.",
  "emailValide": false
}
```

### Token expiré
Si le token de validation a expiré :
```json
{
  "error": "Token de validation invalide ou expiré",
  "success": false
}
```

## Sécurité

- Les tokens de validation expirent après 24 heures
- Les tokens sont supprimés après validation réussie
- Les utilisateurs non validés ne peuvent pas se connecter
- Les mots de passe sont chiffrés avant stockage

## Test en développement

Pour tester sans configurer un vrai serveur SMTP, vous pouvez :

1. Utiliser MailHog (serveur SMTP local)
2. Vérifier les logs de l'application pour voir les emails envoyés
3. Utiliser l'endpoint de renvoi d'email si nécessaire

## Variables d'environnement

| Variable | Description | Exemple |
|----------|-------------|---------|
| `MAIL_USERNAME` | Adresse email d'envoi | `votre-email@gmail.com` |
| `MAIL_PASSWORD` | Mot de passe d'application | `abcd-efgh-ijkl-mnop` |

## Dépannage

### Email non reçu
1. Vérifiez la configuration SMTP
2. Vérifiez les logs de l'application
3. Utilisez l'endpoint de renvoi d'email

### Erreur de connexion SMTP
1. Vérifiez les paramètres de connexion
2. Pour Gmail, assurez-vous d'utiliser un mot de passe d'application
3. Vérifiez que l'authentification à deux facteurs est activée

### Token invalide
1. Vérifiez que le token n'a pas expiré (24h)
2. Vérifiez que le token n'a pas déjà été utilisé
3. Utilisez l'endpoint de renvoi d'email
