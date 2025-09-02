# Test de Validation des Mots de Passe

## Regex utilisée :
```regex
^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$
```

## Tests de mots de passe :

### ✅ Mots de passe valides :
- `MotDePasse123!` ✅
- `Admin123!@#` ✅
- `SecurePass1$` ✅
- `MyPass123@` ✅

### ❌ Mots de passe invalides :
- `123456` ❌ (pas de majuscule, pas de caractère spécial)
- `password` ❌ (pas de majuscule, pas de chiffre, pas de caractère spécial)
- `PASSWORD123` ❌ (pas de minuscule, pas de caractère spécial)
- `Pass1` ❌ (trop court, pas de caractère spécial)

## Test avec le mot de passe "MotDePasse123!" :

1. **Longueur** : 13 caractères ✅ (≥ 8)
2. **Minuscule** : "o", "t", "e", "s", "s", "e" ✅
3. **Majuscule** : "M", "D", "P" ✅
4. **Chiffre** : "1", "2", "3" ✅
5. **Caractère spécial** : "!" ✅

**Résultat** : ✅ VALIDE

## Problème potentiel :
Si vous obtenez encore une erreur avec "MotDePasse123!", cela peut être dû à :
1. Un problème de cache de l'application
2. Une validation qui se fait au mauvais moment
3. Un conflit entre les validations

## Solution recommandée :
1. Redémarrer l'application Spring Boot
2. Vider le cache de la base de données si nécessaire
3. Tester avec un nouveau mot de passe comme "Test123!@#"















