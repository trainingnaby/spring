# TP 02 — Consolidation du socle REST

Consolidation rapide : on vérifie le socle REST (contrat HTTP, validation, erreurs) qui servira aux TP suivants.

## Objectifs

- Vérifier le fonctionnement du socle REST fourni.
- Utiliser les bons codes HTTP (200, 201, 404).
- Valider les corps de requête (Bean Validation).
- Centraliser le traitement des erreurs avec `@RestControllerAdvice` et `ProblemDetail`.

## Démarrage

Travailler uniquement dans `starter/` (Java 21, Maven). Le fonctionnement du TP 01 (générateur PDF, profils, montant maximal, événements, `@Chronometre`, Actuator) est conservé et ne fait pas l'objet d'exercices.

```bash
cd starter
mvn spring-boot:run
```

Importer `requests.postman_collection.json` dans Postman (variables `baseUrl = http://localhost:8080` et `duplicataId`). Les codes HTTP indiqués dans les descriptions des requêtes sont ceux de la **correction**.

## Données de démonstration (profil `dev`, par défaut)

- Utilisateurs : numéros fiscaux `AAA` (alice), `BBB` (bob), `CCC` (claire).
- Trois duplicatas créés au démarrage (`AAA`, `BBB`, `CCC`). Leurs identifiants sont aléatoires : copier un `id` de `GET /api/duplicatas` dans la variable Postman `duplicataId`.
- Montant maximal : 100000.

## Endpoints fournis

| Méthode | URL | Fonctionnalité |
|---|---|---|
| GET | `/api/duplicatas` | Lister les duplicatas |
| GET | `/api/duplicata/{id}` | Rechercher un duplicata |
| POST | `/api/duplicata/dto` | Créer un duplicata (JSON : `numeroFiscal`, `montant`, `annee`) |
| GET | `/api/users`, `/api/users/{numeroFiscal}` | Consulter les utilisateurs |
| POST | `/api/user/dto` | Créer un utilisateur (JSON : `numeroFiscal`, `username`, `password`) |

Les DTO (`DuplicataDto`, `UserDto`) ne servent qu'à recevoir les requêtes. Le mot de passe d'un `AppUser` est accepté en entrée mais jamais renvoyé (`@JsonProperty(access = WRITE_ONLY)`). `MontantException` (montant trop élevé) est déjà fournie : elle remplace `DuplicataException` pour cette règle afin de distinguer les cas.

Le support XML n'existe pas dans le projet : pas de négociation de contenu dans ce TP.

---

## Exercice 1 — Contrat REST

**Classes** : `DuplicataControlleur`, `UserControlleur`.

1. Dans Postman, exécuter *01 - Consultation* (liste, duplicata existant) puis, dans *02 - Creation*, créer un utilisateur, le consulter, créer un duplicata pour lui et le consulter. Constater les codes actuels (200 partout ; 500 sur un identifiant inconnu).
2. **TODO 1.1** `createDuplicataDto` : retourner `201 Created` avec un en-tête `Location` valant l'URL de `GET /api/duplicata/{id}` (utiliser l'id généré par le service).
3. **TODO 1.2** `createUserDto` : retourner `201 Created`.
4. **TODO 1.3** `getDuplicata` : retourner `404 Not Found` si le duplicata n'existe pas. Solution **provisoire** (try/catch + `ResponseEntity`) : elle sera supprimée à l'exercice 3.

**Indice** : `ResponseEntity.created(uri)` ; `ServletUriComponentsBuilder.fromCurrentContextPath()` construit une URL absolue.

**Résultat attendu** : création → 201 (+ `Location` pointant sur une route existante) ; consultation → 200 ; id inconnu → 404 ; aucun mot de passe dans les réponses ; `pdfUrl` produit par le générateur du TP 01.

**Questions**
1. Pourquoi 201 plutôt que 200 lors d'une création ?
2. Quel est le rôle de l'en-tête `Location` ?
3. Quelle différence entre un DTO et un objet métier ?

## Exercice 2 — Validation

**Classes** : `DuplicataDto`, `UserDto`, les deux contrôleurs.

1. **TODO 2.1** `DuplicataDto` : `numeroFiscal` renseigné, `montant` strictement positif, `annee` renseignée.
2. **TODO 2.2** `UserDto` : `numeroFiscal`, `username` et `password` obligatoires ; `password` d'au moins 4 caractères.
3. **TODO 2.3** Ajouter `@Valid` devant les `@RequestBody` concernés.
4. Tester dans Postman le dossier *03 - Validation*, puis dans *04 - Exceptions* le numéro fiscal inconnu et le montant trop élevé.

**Indice** : `montant` et `annee` sont des `Integer` pour que l'absence d'une valeur soit détectable (un `int` vaudrait `0`).

**Résultat attendu** : données mal renseignées rejetées (400 une fois l'exercice 3 fait ; l'application doit déjà ne rien ajouter) ; `GET /api/duplicatas` ne contient aucun duplicata invalide. Les règles du TP 01 (utilisateur existant, montant maximal) fonctionnent toujours ; leurs erreurs sont encore des 500 à ce stade.

**Questions**
1. À quel moment `@Valid` intervient-il ?
2. Pourquoi vérifier le montant maximal dans le service plutôt que dans le DTO ?
3. Différence entre une donnée mal renseignée et un utilisateur inexistant ?

**Piège** : sans `@Valid`, les annotations du DTO sont ignorées sans aucun message.

## Exercice 3 — Gestion centralisée des exceptions 

**Classe** : `GestionnaireExceptions` (`@RestControllerAdvice`), `DuplicataControlleur`.

Utiliser `ProblemDetail` (`title`, `status`, `detail`). Ne pas exposer de trace ni de mot de passe, ne pas lire le message d'une exception pour choisir le code.

| Situation | Code | Exception |
|---|---|---|
| Numéro fiscal inconnu | 404 | `UserException` |
| Duplicata inexistant | 404 | `DuplicataException` |
| Montant trop élevé | 400 | `MontantException` |
| Données invalides | 400 | `MethodArgumentNotValidException` |
| JSON invalide | 400 | `HttpMessageNotReadableException` |

1. **TODO 3.1** Traiter `UserException` et `DuplicataException` (404).
2. **TODO 3.2** Traiter `MontantException` (400).
3. **TODO 3.3** Traiter `MethodArgumentNotValidException` : détail listant les champs invalides (une propriété `erreurs` associant champ et message est un plus) ; traiter aussi `HttpMessageNotReadableException`.
4. **TODO 3.4** Supprimer le try/catch provisoire du TODO 1.3 : le 404 doit venir du gestionnaire.

Exemple attendu :

```json
{ "title": "Utilisateur introuvable", "status": 404,
  "detail": "Aucun utilisateur ne correspond au numéro fiscal fourni." }
```

**Postman** : dossiers *03* et *04* ; vérifier aussi *01* (id inexistant).

**Questions**
1. Rôle de `@RestControllerAdvice` ?
2. Pourquoi éviter un try/catch dans chaque contrôleur ?
3. Différence entre une erreur 400 et une erreur 404 ?

## Exercice 4 — MockMvc 

**Classe** : `ApiTest` (`@SpringBootTest`, `@AutoConfigureMockMvc`, fournie).

- **TODO 4.1** `GET /api/duplicatas` → 200.
- **TODO 4.2** Création valide (`AAA`, montant 500, année 2023) → 201 avec `Location`.
- **TODO 4.3** Création avec `numeroFiscal` vide → 400.

Retirer les `@Disabled` puis lancer `mvn test`. Les tests ne doivent pas dépendre de leur ordre.

---

## Vérification

`mvn test` passe ; toutes les requêtes Postman retournent le code indiqué dans leur description. Comparer avec `correction/` une fois les exercices terminés.
