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

## Exercice 2 — Utilisateurs H2

**Classes** : `AppUserRepository`, `DatabaseUserDetailsService`, `SecurityConfig`.

- **TODO 2.1** Ajouter `Optional<AppUser> findByUsername(String)` au repository ; dans `loadUserByUsername`, chercher l'utilisateur ou lever `UsernameNotFoundException`.
- **TODO 2.2** Construire le `UserDetails` avec `User.withUsername(...)` : mot de passe tel que stocké, autorités issues de `authorities`, `disabled` si `enabled` vaut 0.
- **TODO 2.3** Dans `SecurityConfig`, remplacer le bean en mémoire par un bean retournant `new DatabaseUserDetailsService(...)`. Il ne doit rester qu'un seul `UserDetailsService`.
- Relancer les requêtes de l'exercice 1, puis dossier *02*. Facultatif : voir les hachages BCrypt dans la console H2 (`/h2-console`, JDBC URL `jdbc:h2:mem:dbduplicata`, `sa` / `sa`, connexion HTTP en emma).

**Résultats attendus** : bob 200 (401 avant) ; utilisateur inexistant 401 ; mauvais mot de passe 401 ; les résultats de l'exercice 1 sont inchangés.

**Question** : quel est le rôle respectif de `UserDetailsService` et de `PasswordEncoder` ?

## Exercice 3 — Authentification par formulaire

**Classe** : `SecurityConfig` (chaîne web). Pages et contrôleur fournis (`/web/duplicatas`, page de connexion générée par Spring Security).

- **TODO 3.1** Règles : `/login`, `/error`, `/web/access-denied` et les ressources statiques sans authentification ; `GET /web/duplicatas` pour tout utilisateur authentifié ; `POST /web/**` réservé à ADMIN ; le reste refusé.
- **TODO 3.2** Activer `formLogin` (`defaultSuccessUrl("/web/duplicatas", true)`, `permitAll()`) et la déconnexion par défaut (`logout(Customizer.withDefaults())` : `POST /logout`, puis retour sur `/login?logout`). Ne pas désactiver CSRF, ne pas utiliser `STATELESS`.
- Navigateur : ouvrir `/web/duplicatas` (redirection vers `/login`), se connecter avec alice, consulter, se déconnecter, se connecter avec emma. Observer le cookie `JSESSIONID`. Vérifier que l'API répond toujours en Basic.

**Résultat attendu** : redirection vers `/login` sans session ; après connexion, la liste des duplicatas ; l'API ne crée aucun cookie de session.

**Question** : pourquoi le navigateur ne demande-t-il pas de ressaisir le mot de passe à chaque consultation après la connexion par formulaire ?

## Exercice 4 — Sécurité des méthodes et des vues

### Partie A — `@PreAuthorize`

- **TODO 4.1** Ajouter `@EnableMethodSecurity` sur `SecurityConfig`.
- **TODO 4.2** Ajouter `@PreAuthorize("hasRole('ADMIN')")` sur `DuplicataService.modifierMontant`.
- Pour voir son effet, autoriser **temporairement** USER sur la règle `PATCH` (TODO 1.1) : alice obtient 200 avant le TODO 4.2, 403 après. Remettre ensuite la règle ADMIN : la correction garde les deux niveaux de protection.

### Partie B — Vues Thymeleaf (`templates/duplicatas.html`)

- **TODO 4.3** Afficher le nom de l'utilisateur connecté (`sec:authentication="name"`).
- **TODO 4.4** Réserver le formulaire de modification aux administrateurs (`sec:authorize="hasRole('ADMIN')"`).
- Navigateur : alice voit la liste sans formulaire ; emma voit aussi le formulaire. Masquer un formulaire n'est pas une protection : le contrôle réel est fait côté serveur (routes et méthodes).

**Question** : pourquoi sécuriser une méthode métier alors que le contrôleur et la vue sont déjà protégés ?

## Exercice 5 — Protection CSRF

Réutiliser le formulaire de modification d'emma, sans rien modifier.

1. Connecté en emma, inspecter le HTML du formulaire : champ caché `_csrf` ajouté par `th:action`.
2. Soumettre normalement : modification réussie et retour sur la liste.
3. Dans les outils de développement, supprimer le champ `_csrf` puis soumettre : **403**. Recharger la page pour retrouver un formulaire valide.

Ne pas désactiver CSRF. La déconnexion est aussi un `POST` avec token.

**Question** : pourquoi un utilisateur correctement authentifié peut-il recevoir une réponse 403 lorsqu'il soumet un formulaire ?

---

## Vérification

Les requêtes Postman retournent les codes indiqués ; le parcours navigateur correspond aux résultats attendus. Comparer avec `correction/` une fois les exercices terminés.
