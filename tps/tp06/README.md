# TP 06 — Spring Security : Basic, formulaire, H2, méthodes, vues et CSRF

Durée cible : 45 à 60 minutes, cinq exercices. Base : le TP03 (JPA, H2 en mémoire). Aucun serveur externe.

## Démarrage

Travailler dans `starter/` (Java 21, Maven).

```bash
cd starter
mvn spring-boot:run
```

- Postman : importer `requests.postman_collection.json` (variables `baseUrl` et `duplicataId`, mise à jour par « Consultation avec alice »). L'authentification Basic est celle de chaque requête Postman. Les codes des descriptions sont ceux de la **correction**.
- Navigateur : http://localhost:8080/web/duplicatas (formulaire, Thymeleaf, CSRF).
- Données : 5 utilisateurs, 30 duplicatas.

## Comptes pédagogiques

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| alice | alice123 | `ROLE_USER` |
| bob, claire, david | bob123, claire123, david123 | `ROLE_USER` |
| emma | emma123 | `ROLE_ADMIN` |

En base H2 les mots de passe sont encodés en BCrypt (jamais renvoyés par l'API). Un rôle est stocké avec son préfixe `ROLE_` dans `authorities` : `hasRole("ADMIN")` teste `ROLE_ADMIN`.

## Architecture (fournie)

Une application, deux chaînes de sécurité dans `SecurityConfig` :

| Chaîne | Routes | Mode |
|---|---|---|
| API (`@Order(1)`) | `/api/**` | HTTP Basic, sans session, 401/403, CSRF désactivé sur cette chaîne seulement |
| Web | le reste (`/login`, `/web/**`) | formulaire, session `JSESSIONID`, CSRF actif |

Une petite chaîne `@Order(0)` (profil `dev`) protège la console H2 : réservée à ADMIN, frames `SAMEORIGIN`, exceptions limitées à `/h2-console`. Le `PasswordEncoder` BCrypt, `WebControlleur` et les pages Thymeleaf sont fournis.

---

## Exercice 1 — HTTP Basic et autorisation par URL

**Classe** : `SecurityConfig` (chaîne API). Au départ : deux utilisateurs en mémoire (alice USER, emma ADMIN) et une règle provisoire `authenticated()`.

- **TODO 1.1** Remplacer la règle provisoire par des règles `authorizeHttpRequests` / `requestMatchers` (les plus spécifiques d'abord) :
  - `PATCH /api/duplicata/*/montant` : ADMIN ;
  - `GET /api/duplicatas/**` et `GET /api/duplicata/*` : USER ou ADMIN ;
  - `POST /api/duplicata/dto` : USER ou ADMIN ;
  - `/api/users/**`, `/api/user/**`, `/api/demo/**` : ADMIN ;
  - tout le reste : refusé.
- **TODO 1.2** Activer HTTP Basic (`httpBasic(Customizer.withDefaults())`).
- Postman, dossiers *01* et *03*.

**Résultats attendus** : sans authentification 401 ; alice (consultation) 200 ; mauvais mot de passe 401 ; modification avec alice 403, avec emma 200 ; utilisateurs avec alice 403, avec emma 200.

**Question** : quelle différence entre une réponse HTTP 401 et une réponse HTTP 403 ?

