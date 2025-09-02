# Configuration CORS pour Angular Frontend

## Vue d'ensemble

Cette documentation décrit la configuration CORS (Cross-Origin Resource Sharing) mise en place pour permettre à votre frontend Angular (port 4200) de communiquer avec le backend Spring Boot.

## Configuration mise en place

### 1. Configuration principale dans SecurityConfig.java (Recommandée)

La configuration principale se trouve dans `SecurityConfig.java` avec la méthode `corsConfigurationSource()` :

```java
@Bean("secondaryCorsConfig")
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    
    // Configuration CORS spécifique pour Angular (port 4200)
    configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:4200",  // Angular development server
            "http://127.0.0.1:4200"   // Alternative localhost
    ));
    configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"
    ));
    configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Requested-With",
            "X-CSRF-TOKEN",
            "Accept",
            "Origin",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
    ));
    configuration.setExposedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-CSRF-TOKEN"
    ));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### 2. Configuration MVC (ressources statiques uniquement)

Dans `MvcConfig.java`, seule la configuration des ressources statiques est conservée :

```java
@Override
public void addResourceHandlers(ResourceHandlerRegistry registry) {
    // Configuration des ressources statiques
    registry.addResourceHandler("/static/**")
            .addResourceLocations("classpath:/static/");
    registry.addResourceHandler("/public/**")
            .addResourceLocations("classpath:/public/");
}
```

> **Note :** La configuration CORS a été retirée de MVC pour éviter les conflits avec la configuration Security plus robuste.

### 3. Annotations @CrossOrigin sur les contrôleurs

Tous les contrôleurs REST ont été mis à jour avec l'annotation `@CrossOrigin` :

```java
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {
    // ...
}
```

Contrôleurs mis à jour :
- `AuthController`
- `CandidatureController`
- `ElectionController`
- `ProfilEtudiantController`
- `StatistiquesController`
- `FiliereController`
- `VoteController`
- `TestController`
- `UtilisateurController`

## Origines autorisées

- `http://localhost:4200` - Serveur de développement Angular standard
- `http://127.0.0.1:4200` - Alternative localhost

## Méthodes HTTP autorisées

- GET
- POST
- PUT
- DELETE
- PATCH
- OPTIONS
- HEAD

## En-têtes autorisés

- Authorization (pour JWT)
- Content-Type
- X-Requested-With
- X-CSRF-TOKEN
- Accept
- Origin
- Access-Control-Request-Method
- Access-Control-Request-Headers

## En-têtes exposés

- Authorization
- Content-Type
- X-CSRF-TOKEN

## Configuration de sécurité

- `allowCredentials: true` - Permet l'envoi de cookies et d'en-têtes d'authentification
- `maxAge: 3600` - Cache les pré-requêtes CORS pendant 1 heure

## Test de la configuration

Pour tester que la configuration CORS fonctionne correctement :

1. Démarrez votre backend Spring Boot
2. Démarrez votre frontend Angular sur le port 4200
3. Effectuez une requête depuis Angular vers une API du backend
4. Vérifiez dans les outils de développement du navigateur (onglet Network) que les requêtes passent sans erreur CORS

## Dépannage

Si vous rencontrez des erreurs CORS :

1. Vérifiez que votre frontend Angular tourne bien sur le port 4200
2. Assurez-vous que le backend est démarré
3. Vérifiez les logs du backend pour d'éventuelles erreurs
4. Utilisez les outils de développement du navigateur pour diagnostiquer les problèmes CORS

## Sécurité

Cette configuration est sécurisée car elle :
- Limite les origines autorisées uniquement au port 4200
- N'autorise que les méthodes HTTP nécessaires
- Configure correctement les en-têtes d'authentification
- Utilise des origines spécifiques plutôt que des wildcards
- Centralise la configuration CORS au niveau Security pour une meilleure cohérence

## Pourquoi cette approche ?

### ✅ Avantages de la configuration Security :
- **Sécurité renforcée** : Contrôle granulaire des en-têtes et méthodes
- **Cohérence** : S'intègre parfaitement avec votre système d'authentification JWT
- **Flexibilité** : Permet des configurations spécifiques par endpoint si nécessaire
- **Maintenance** : Une seule source de vérité pour la configuration CORS
- **Performance** : Évite les conflits entre différentes configurations CORS
