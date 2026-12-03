# TP 05 — Spring Data REST et Spring HATEOAS

Base : le TP03 (JPA, H2 en mémoire). Aucun Docker ni serveur externe.

## Démarrage

Travailler dans `starter/` (Java 21, Maven).

```bash
cd starter
mvn spring-boot:run
```

- Importer `requests.postman_collection.json` (variables `baseUrl = http://localhost:8080` et `duplicataId`, mise à jour par la requête « Liste des duplicatas »).
- Fournis : les dépendances `spring-boot-starter-data-rest` et `spring-boot-starter-hateoas`, la configuration `spring.data.rest.*` (préfixe `/data`, pages de 5, 20 au maximum, repositories **annotés** uniquement) et `RestConfig`.
- Les contrôleurs existants restent sous `/api` ; Spring Data REST génère ses endpoints sous `/data`.
- `RestConfig` désactive `POST` sur la collection et `PUT`, `PATCH`, `DELETE` sur les duplicatas : les écritures automatiques contourneraient `DuplicataService` (validation, URL du PDF). Créations et modifications restent sous `/api`.
- Données : 5 utilisateurs et 30 duplicatas ; les identifiants ne commencent pas forcément à 1. Les chiffres valent pour les données initiales.
- Les codes et résultats des descriptions Postman sont ceux de la **correction**.

---

## Exercice 1 — Exposer un repository

**Classe** : `DuplicataRepository`.

- **TODO 1.1** Annoter l'interface avec `@RepositoryRestResource(path = "duplicatas", collectionResourceRel = "duplicatas")`. Aucun nouveau repository, aucun contrôleur.
- Redémarrer, puis Postman, dossier *01* : racine `/data`, liste, consultation, pagination et tri, tentative d'écriture, utilisateurs.
- Observer `_links`, `_embedded`, `self`, la pagination et le type `application/hal+json` ; comparer avec `GET /api/duplicatas`.

**Résultats attendus** : racine avec le lien `duplicatas` ; 30 éléments en 6 pages de 5 ; tri par montant décroissant (15000, 14100, 13200, 12500, 11000) ; `POST /data/duplicatas` → 405 ; `/data/users` → 404.

**Question** : quelle différence entre un contrôleur REST classique et un repository exposé avec Spring Data REST ?

## Exercice 2 — Exposer des recherches

**Classe** : `DuplicataRepository`.

- **TODO 2.1** Sur `findByNumeroFiscal`, ajouter `@RestResource(path = "parNumeroFiscal", rel = "parNumeroFiscal")` et `@Param("numeroFiscal")` sur le paramètre.
- **TODO 2.2** Sur `rechercherNative`, ajouter `@RestResource(exported = false)`.
- Postman, dossier *02* : liste des recherches, recherche par numéro fiscal, méthode non exposée.
- Le formateur montre la projection fournie : `GET /data/duplicatas?projection=resume`.

**Résultats attendus** : `/search` contient `parNumeroFiscal` mais plus `rechercherNative` ; numéro fiscal `1000000000003` → 6 duplicatas ; `/search/rechercherNative` → 404 (la méthode reste utilisable depuis le service).

**Question** : comment contrôler les méthodes d'un repository exposées sous forme d'API REST ?

## Exercice 3 — Spring HATEOAS dans un contrôleur classique

**Classe** : `DuplicataControlleur.getDuplicataHateoas` (`GET /api/hateoas/duplicatas/{id}`, squelette fourni ; les endpoints `/api` existants ne changent pas).

- **TODO 3.1** Transformer le duplicata en `EntityModel<Duplicata>` (`EntityModel.of`).
- **TODO 3.2** Ajouter le lien `self` avec `linkTo(methodOn(...))`, vers cet endpoint.
- **TODO 3.3** Ajouter le lien `duplicatas` vers `listDuplicatas()`.
- Ne pas écrire les URL à la main.
- Postman, dossier *03* : consultation classique, consultation HATEOAS, puis suivre les liens `self` et `duplicatas`.
- Le formateur montre `GET /api/hateoas/duplicatas` (`CollectionModel`, fourni).

**Résultats attendus** : mêmes données que l'endpoint classique, plus `_links.self` (vers `/api/hateoas/duplicatas/{id}`) et `_links.duplicatas` (vers `/api/duplicatas`), en `application/hal+json`.

**Question** : quel est l'intérêt de fournir des liens dans une réponse REST plutôt que de demander au client de connaître toutes les URL ?

