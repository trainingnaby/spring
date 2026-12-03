# TP 03 — Spring Data JPA

Le socle des TP précédents (REST, validation, exceptions, générateur d'URL PDF) est conservé.

## Démarrage

Travailler dans `starter/` (Java 21, Maven, base H2 en mémoire).

```bash
cd starter
mvn spring-boot:run
```

- Importer `requests.postman_collection.json` (variables `baseUrl = http://localhost:8080` et `duplicataId`, mise à jour par la première requête).
- Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:dbduplicata`, utilisateur `sa`, mot de passe `sa`).
- Le starter compile et démarre tel quel ; les méthodes à compléter retournent une valeur vide (liste vide, 0) tant que le TODO n'est pas fait.
- Les codes et chiffres des descriptions Postman sont ceux de la **correction**.

## Données de démonstration (profil `dev`, par défaut)

- 5 utilisateurs `1000000000001` à `1000000000005` (alice, bob, claire, david, emma), chacun avec une adresse.
- 30 duplicatas déterministes (6 par utilisateur). Leurs identifiants ne commencent pas forcément à 1.
- Les résultats chiffrés ci-dessous valent pour les données initiales, avant toute création ou modification.

---

## Exercice 1 — Configuration JPA et repositories 

**Objectif** : observer ce que Spring Data JPA fournit. **Aucun code à modifier.**

1. Démarrer l'application, ouvrir la console H2 et consulter les tables.
2. Ouvrir `DuplicataRepository` : repérer les méthodes héritées de `JpaRepository` (`save`, `findById`, `findAll`, `count`, `deleteById`).
3. Postman, dossier *01* : liste, consultation, total, création.

**Résultat attendu** : 30 duplicatas ; création → 201 ; total 31 après la création.

**Question** : quelle classe implémente `DuplicataRepository` à l'exécution ?

## Exercice 2 — Méthodes dérivées

**Classes** : `DuplicataRepository`, `DuplicataService`.

- **TODO 2.1** Ajouter dans le repository les trois signatures : `findByNumeroFiscal`, `countByMontantGreaterThan`, `findByAnneeAndMontantGreaterThan` (l'année est de type `Year`).
- **TODO 2.2** Les appeler dans les trois méthodes du service.
- Tester avec Postman, dossier *02*.

**Résultats attendus**

| Requête | Résultat |
|---|---|
| numéro fiscal `1000000000003` | 6 duplicatas |
| montant > 4500 | 16 |
| année 2024 et montant > 4500 | 3 |

**Question** : comment Spring Data déduit-il la requête du nom de la méthode ?

## Exercice 3 — Requêtes personnalisées avec `@Query`

**Classes** : `DuplicataRepository`, `DuplicataService`.

- **TODO 3.1** Écrire en JPQL `rechercherParMontant(int montant)` : duplicatas dont le montant est strictement supérieur (`@Query` et `@Param`).
- **TODO 3.2** L'appeler dans le service.
- Postman, dossier *03* : JPQL puis SQL natif (fourni), avec `min=14000`.
- Le formateur présente `rechercherNative` (SQL natif) et `modifierMontant` (`@Modifying`, `@Transactional`), déjà fournis. La requête « Modifier le montant » change les données : la lancer en dernier.

**Résultat attendu** : 2 duplicatas pour un montant supérieur à 14000, en JPQL comme en SQL natif.

**Question** : quelle différence entre JPQL et SQL natif (noms utilisés) ?

## Exercice 4 — Pagination, tri et projection

### Partie A — Pagination et tri

**Classe** : `DuplicataService.findAllByPaging` (le `Pageable` est déjà construit).

- **TODO 4.1** Appeler `duplicataRepository.findAll(pageable)`.
- Postman, dossier *04* : page 0 puis page 1 avec `size=5&sort=montant,desc`.

**Résultat attendu** : 5 éléments par page triés par montant décroissant (page 0 : 15000, 14100, 13200, 12500, 11000), `totalElements` = 30, `totalPages` = 6.

### Partie B — Projection par interface

**Classes** : `AppUserProjection`, `AppUserRepository`, `UserService`.

- **TODO 4.2** Déclarer dans `AppUserProjection` les getters `getNumeroFiscal()` et `getUsername()`.
- **TODO 4.3** Ajouter dans `AppUserRepository` : `List<AppUserProjection> findAllProjectedBy();`
- **TODO 4.4** L'appeler dans `UserService.findAllProjections()`.
- Postman : « Projection des utilisateurs », puis la consultation normale. Observer le SQL dans la console.

**Résultat attendu** : 5 utilisateurs avec seulement `numeroFiscal` et `username` ; la consultation normale expose plus de champs et jamais le mot de passe.

**Questions**
1. Quelle différence entre une `Page` et une simple `List` dans la réponse ?
2. Quelles colonnes le SQL de la projection sélectionne-t-il ?

