# TP 08 — Introduction à Spring WebFlux et Spring Data R2DBC

Application indépendante des TP précédents : Java 21, Spring Boot 3.5.3, WebFlux, Spring Data R2DBC, H2 en mémoire, port **8081** (à côté d'une application Spring MVC sur 8080). Aucun `block()`, `subscribe()` ni `Thread.sleep()` dans le code.

## Objectifs

Voir la différence entre Spring MVC et Spring WebFlux, utiliser `Mono` et `Flux`, un repository réactif, une recherche dérivée, un flux Server-Sent Events, et (démonstration) Spring Security réactif.

## Démarrage

```bash
cd starter
mvn spring-boot:run
```

- Postman : importer `requests.postman_collection.json` (variable `baseUrl` = `http://localhost:8081`).
- Six duplicatas sont chargés au démarrage par `schema.sql` et `data.sql` (H2 en mémoire, accès R2DBC) : `numeroFiscal` / montant / année : 1000000000001 / 2500 / 2024, 1000000000001 / 6000 / 2023, 1000000000002 / 4500 / 2024, 1000000000003 / 8000 / 2024, 1000000000003 / 1200 / 2023, 1000000000004 / 9500 / 2022.
- Les `TODO` du starter retournent des valeurs vides : l'application démarre dès le début, les réponses se remplissent au fil des exercices. Redémarrer après chaque modification.
- Fournis : configuration, entité `Duplicata` (`@Table`, `@Id` Spring Data), contrôleurs, sécurité, SSE.

## Exercice 1 — Mono et Flux

Classe `DemoControlleur`.

- **TODO 1.1** : `mono()` retourne `Mono.just("Bonjour WebFlux")` au lieu de `Mono.empty()`.
- **TODO 1.2** : `flux()` retourne `Flux.just("Alice", "Bob", "Emma").map(Personne::new)` au lieu de `Flux.empty()` (le `map` emballe chaque prénom dans un petit objet, car Jackson n'encode pas un simple `String` en JSON).

| Requête | Résultat attendu |
|---|---|
| `GET /api/demo/mono` | `Bonjour WebFlux` |
| `GET /api/demo/flux` | `[{"nom":"Alice"},{"nom":"Bob"},{"nom":"Emma"}]` |

```java
// Spring MVC                          // Spring WebFlux
Duplicata trouver(Long id);            Mono<Duplicata> trouver(Long id);
List<Duplicata> trouverTous();         Flux<Duplicata> trouverTous();
```

`Mono` : zéro ou une valeur, ou une erreur. `Flux` : zéro, une ou plusieurs valeurs (éventuellement sans fin), ou une erreur. Ce sont des *publishers* : ils décrivent un traitement susceptible de produire des données. Dans le contrôleur, Spring s'abonne : ne jamais appeler `subscribe()` ou `block()`. Retourner un `Mono` ou un `Flux` ne rend pas à lui seul un traitement non bloquant.

**Question** : quelle est la différence entre Mono et Flux ?

## Exercice 2 — Repository réactif R2DBC

`DuplicataRepository` étend `ReactiveCrudRepository<Duplicata, Long>`, à la place de `JpaRepository<Duplicata, Long>`.

| Spring Data JPA | Spring Data R2DBC |
|---|---|
| `Optional<Duplicata> findById(Long id)` | `Mono<Duplicata> findById(Long id)` |
| `List<Duplicata> findAll()` | `Flux<Duplicata> findAll()` |
| `Duplicata save(Duplicata d)` | `Mono<Duplicata> save(Duplicata d)` |
| `long count()` | `Mono<Long> count()` |
| `void deleteById(Long id)` | `Mono<Void> deleteById(Long id)` |

R2DBC donne un accès réactif aux bases relationnelles ; JPA et JDBC sont normalement bloquants.

- **TODO 2.2** (`DuplicataControlleur.trouverTous`) : `return repository.findAll();`
- **TODO 2.4**, deux étapes : ajouter dans `DuplicataRepository` `Flux<Duplicata> findByMontantGreaterThan(Integer montant);` (importer `reactor.core.publisher.Flux`), puis dans `rechercher` : `return repository.findByMontantGreaterThan(montant);`. Les conventions de nommage sont celles de Spring Data JPA.

Méthodes fournies : `trouver` (`map()` transforme la valeur, `defaultIfEmpty()` répond quand le `Mono` est vide) et `creer` (`save`).

| Requête | Résultat attendu |
|---|---|
| `GET /api/duplicatas` | 6 duplicatas |
| `GET /api/duplicatas/1` | 200 |
| `GET /api/duplicatas/999` | 404 |
| `GET /api/duplicatas/recherche?montant=4500` | 3 duplicatas : 6000, 8000, 9500 |
| `POST /api/duplicatas` (JSON, sans `id`) | 201 et un `id` généré (7) |

**Question** : pourquoi utilise-t-on ReactiveCrudRepository plutôt que JpaRepository dans cette application ?

## Exercice 3 — Observer un flux avec SSE

La méthode `stream()` est fournie : `repository.findAll().delayElements(Duration.ofSeconds(1))`, avec `text/event-stream`.

```bash
curl -N http://localhost:8081/api/duplicatas/stream      # Windows : curl.exe -N ...
```

Les six duplicatas arrivent un par seconde, sans attendre la fin du traitement. `delayElements()` introduit un délai artificiel sans `Thread.sleep()` ; le SSE ne démontre pas à lui seul un gain de performance. Comparer `GET /api/duplicatas` (JSON complet d'un coup) et `GET /api/duplicatas/stream` (événements progressifs). Cas d'usage : progression d'un traitement, tableau de bord mis à jour, notifications serveur vers navigateur.

**Question** : quelle est la différence observable entre les deux endpoints ?

## Démo — Spring Security réactif

Classe `SecurityConfig` : `SecurityWebFilterChain` et `ServerHttpSecurity`. Profil par défaut : tout est ouvert (les exercices fonctionnent sans authentification). Profil `secure` : HTTP Basic, sauf `/api/demo/**`. Une seule chaîne est active à la fois. Utilisateur `alice` / `alice123` (rôle `USER`) via `MapReactiveUserDetailsService`, mot de passe stocké en BCrypt.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=secure
```

| Requête (dossier *04*) | Résultat attendu |
|---|---|
| `GET /api/demo/mono` sans authentification | 200 |
| `GET /api/duplicatas` sans authentification | 401 |
| `GET /api/duplicatas` avec Basic alice / alice123 | 200 |

CSRF est désactivé par simplification : API locale testée avec Postman. HTTP Basic utilisé depuis un navigateur peut présenter un risque CSRF.

| Spring MVC | Spring WebFlux |
|---|---|
| Filter | WebFilter |
| SecurityFilterChain | SecurityWebFilterChain |
| HttpSecurity | ServerHttpSecurity |
| authorizeHttpRequests | authorizeExchange |
| requestMatchers | pathMatchers |
| UserDetailsService | ReactiveUserDetailsService |
| AuthenticationManager | ReactiveAuthenticationManager |
| SecurityContextHolder | ReactiveSecurityContextHolder |

Le contexte de sécurité réactif repose sur le Reactor Context et non sur un contexte associé au thread. Une API réactive peut aussi être un OAuth2 Resource Server avec JWT (hors de ce TP).
