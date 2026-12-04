# TP 07 — Spring Security : JWT, Keycloak et OpenID Connect

Deux TODO dans `SecurityConfig`. Base : le TP06. Keycloak devient la source des identités et des rôles ; H2 reste la base des données métier.

## Démarrage

Prérequis : Java 21, Maven, Docker.

```bash
docker compose up -d      # Keycloak 26.4.7 sur 127.0.0.1:8180, realm « formation » importé automatiquement
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8180/realms/formation/.well-known/openid-configuration   # 200 = prêt (1 à 2 min)
cd starter && mvn spring-boot:run     # port 8080
```

Console Keycloak : http://localhost:8180/admin (`admin` / `admin123`). Postman : importer `requests.postman_collection.json`. Remise à zéro : `docker compose down`, puis `docker compose up -d`. Ne pas lancer `starter` et `correction` en même temps (port 8080). Configuration réservée à la formation locale (mode `start-dev`, HTTP, secrets pédagogiques).

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| alice | alice123 | `USER` |
| emma | emma123 | `ADMIN` |

Fournis : realm, clients (`duplicata-postman` public avec PKCE, `duplicata-web` confidentiel), rôles, audience `duplicata-api`, propriétés `spring.security.oauth2.*`, convertisseur de rôles, mapper des rôles OIDC, déconnexion OIDC.

## Démonstration : Keycloak et JWT

1. Console Keycloak : realm `formation`, utilisateurs alice et emma, rôles `USER` et `ADMIN`, clients `duplicata-postman` et `duplicata-web`. Keycloak authentifie, connaît les rôles et délivre des tokens ; Spring Security les exploite.
2. Postman, dossier *01* : métadonnées OpenID Connect, puis clés publiques (JWKS).
3. Obtenir le token d'alice : collection, onglet *Authorization*, **Get New Access Token** (alice / alice123), **Use Token**. Après le TODO 1, la requête *2. Consultation avec alice* affiche le header et le payload du JWT dans la console Postman (*View > Show Postman Console*) ; le décodage est local.
4. Observer : `alg` RS256, `kid`, `iss`, `sub`, `exp`, `aud` (`duplicata-api`), `preferred_username`, `realm_access.roles`.

Keycloak signe le JWT avec sa clé privée ; Spring Security vérifie la signature avec la clé publique du JWKS. Décoder n'est pas vérifier : header et payload sont seulement encodés.

## TODO 1 — Resource Server

Dans `SecurityConfig`, chaîne API (`/api/**`, sans session), ajouter :

```java
http.oauth2ResourceServer(oauth2 -> oauth2
    .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));
```

Le convertisseur `jwtAuthenticationConverter` est fourni. Il intervient après la validation du JWT et transforme `realm_access.roles` en `ROLE_USER` / `ROLE_ADMIN` ; le nom de l'utilisateur est `preferred_username`. Redémarrer, puis dossier *02* de Postman :

| Requête | Résultat |
|---|---|
| 1. Consultation sans token | 401 |
| 2. Consultation avec alice | 200 |
| 3. Modification avec alice | 403 |
| 4. Modification avec emma | 200 |

Le token d'alice sert aux requêtes 2 et 3. Pour emma : onglet *Authorization* de la requête 4, **Get New Access Token** ; si Keycloak propose encore alice, **Clear cookies** dans la fenêtre de connexion Postman. Un token dure 5 minutes. À dire : un token invalide ou expiré donne 401 ; sans le convertisseur, Spring ne verrait pas les rôles de Keycloak et refuserait les accès par rôle (403).

## TODO 2 — OpenID Connect dans l'application web

Dans `SecurityConfig`, chaîne web (`/web/**`, session HTTP, CSRF actif), ajouter :

```java
http.oauth2Login(oauth2 -> oauth2
    .defaultSuccessUrl("/web/duplicatas", true));
```

Le navigateur est redirigé vers Keycloak, qui authentifie l'utilisateur et renvoie un code d'autorisation ; Spring Boot échange ce code contre des tokens, puis ouvre une session locale. Ouvrir http://localhost:8080/web/duplicatas :

1. se connecter avec alice : liste des duplicatas, sans formulaire de modification ;
2. se déconnecter (retour sur Keycloak, la session SSO est aussi terminée) ;
3. se connecter avec emma : formulaire visible, modifier un montant.

## Schémas

```text
Postman                                    Keycloak                          Spring Boot API
   | -- authentification OAuth2 (PKCE) ------> |                                    |
   | <-------------- Access Token JWT -------- |                                    |
   | -- Authorization: Bearer JWT -------------------------------------------------> |
   |                                           validation du JWT, conversion des rôles, autorisation
   |                                                                                 v
   |                                                                       DuplicataControlleur
```

```text
BearerTokenAuthenticationFilter -> AuthenticationManager -> JwtAuthenticationProvider
   -> JwtDecoder (validation : signature, émetteur, dates, audience)
   -> JwtAuthenticationConverter (realm_access.roles -> ROLE_USER, ROLE_ADMIN)
   -> Authentication -> SecurityContext -> contrôle des accès
```

`JwtDecoder` utilise les clés publiques publiées par Keycloak. Tant que les clés sont disponibles, Spring Security n'a pas besoin de contacter Keycloak pour vérifier chaque JWT.

```text
Navigateur -- GET /web/duplicatas --> Spring Boot -- redirection --> Keycloak
Keycloak : authentification, retour du code d'autorisation --> Spring Boot
Spring Boot : échange du code avec Keycloak, validation des tokens, mapping des rôles OIDC, session
   --> page Thymeleaf
```

| API REST | Application web |
|---|---|
| Access Token | Authentification OIDC |
| `JwtAuthenticationConverter` | Mapper des autorités OIDC (`grantedAuthoritiesMapper`) |
| `realm_access.roles` de l'Access Token | Rôles de l'ID Token fourni par Keycloak |
| Stateless | Session HTTP |

Classes à ouvrir : `rolesKeycloak`, `keycloakJwtConverter` et `grantedAuthoritiesMapper` dans `SecurityConfig`. Dans les deux cas, Spring Security obtient des autorités `ROLE_USER` ou `ROLE_ADMIN`.

## Questions

1. Pourquoi Spring Security doit-il convertir les rôles Keycloak en autorités ?
2. Pourquoi l'application Spring Boot n'a-t-elle plus besoin de vérifier elle-même les mots de passe ?

Synthèse orale : JWT, format de token. OAuth2, protocole de délégation d'autorisation. OpenID Connect, couche d'identité au-dessus d'OAuth2. Keycloak, fournisseur d'identité et serveur d'autorisation. Resource Server, API qui valide les Access Tokens. OAuth2 Client, application qui interagit avec le fournisseur d'identité.
