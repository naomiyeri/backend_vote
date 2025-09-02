# Diagnostic Email - Guide de test

## Problème identifié
Les emails de validation ne sont pas envoyés lors de l'inscription, même si les données sont bien sauvegardées en base.

## Étapes de diagnostic

### 1. Vérifier la configuration email
```bash
# Test de la configuration
GET http://localhost:8080/api/email-test/config
```

### 2. Tester l'envoi d'email directement
```bash
# Test d'envoi d'email
POST http://localhost:8080/api/email-test/test?email=votre-email@example.com
```

### 3. Vérifier les logs de l'application
Regardez les logs de l'application pour voir :
- "Tentative d'envoi d'email de validation à: ..."
- "Email envoyé avec succès à: ..."
- Ou les erreurs détaillées

### 4. Test d'inscription avec logs détaillés
```bash
# Inscription avec monitoring des logs
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "nom": "Test",
  "prenom": "Email",
  "email": "votre-email@example.com",
  "password": "MotDePasse123!",
  "role": "ETUDIANT"
}
```

## Problèmes possibles et solutions

### Problème 1: Configuration SMTP incorrecte
**Symptômes :** Erreur de connexion SMTP
**Solution :** Vérifier les paramètres Gmail

### Problème 2: Mot de passe d'application incorrect
**Symptômes :** Erreur d'authentification
**Solution :** Générer un nouveau mot de passe d'application

### Problème 3: Firewall/antivirus bloque l'envoi
**Symptômes :** Timeout de connexion
**Solution :** Désactiver temporairement le firewall

### Problème 4: Gmail bloque l'envoi
**Symptômes :** Erreur "Less secure app access"
**Solution :** Activer l'authentification à deux facteurs

## Configuration Gmail recommandée

1. **Activer l'authentification à deux facteurs**
2. **Générer un mot de passe d'application**
3. **Utiliser les paramètres SMTP :**
   - Host: smtp.gmail.com
   - Port: 587
   - TLS: Activé

## Variables d'environnement à vérifier

```bash
echo $env:MAIL_USERNAME
echo $env:MAIL_PASSWORD
```

## Test rapide avec curl

```bash
# Test de configuration
curl -X GET http://localhost:8080/api/email-test/config

# Test d'envoi
curl -X POST "http://localhost:8080/api/email-test/test?email=votre-email@example.com"
```


