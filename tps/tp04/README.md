# TP 04 — Spring Data Elasticsearch

Le TP03 (JPA) est conservé : **H2 reste la source de vérité**, Elasticsearch est un index de recherche complémentaire.

## Démarrage

Prérequis : Java 21, Maven, Docker.

```bash
docker compose up -d --wait      # Elasticsearch 8.18.8 sur 127.0.0.1:9200
cd starter
mvn spring-boot:run
```

- La dépendance `spring-boot-starter-data-elasticsearch` et `spring.elasticsearch.uris=http://localhost:9200` sont fournies : rien à configurer.
- Vérifier la connexion : `GET http://localhost:9200` (Postman, dossier *01*).
- **Ne pas lancer `starter` et `correction` en même temps** (même port 8080, même Elasticsearch).
- Remise à zéro : arrêter l'application, `docker compose down` (aucun volume : l'index est perdu), puis relancer `docker compose up -d --wait`.
- La sécurité Elasticsearch est désactivée et le port publié sur `127.0.0.1` uniquement : configuration réservée à cette démonstration locale.
- Postman : importer `requests.postman_collection.json` (variables `baseUrl`, `elasticUrl`, `duplicataId`). Les résultats attendus sont ceux de la correction.

## Données

Au démarrage : 5 utilisateurs et 30 duplicatas dans H2 (profil `dev`). **L'index Elasticsearch est vide** : on n'y indexe que les duplicatas créés pendant le TP, via l'API REST.

---

## Exercice 1 — Document et repository

**Classes** : `DuplicataDocument` (déjà complète sauf les annotations), `DuplicataElasticRepository`, `DuplicataService`.

- **TODO 1.1** Déclarer la classe comme document de l'index `duplicatas` (`@Document`).
- **TODO 1.2** Annoter l'identifiant avec `@Id` de **Spring Data** (`org.springframework.data.annotation.Id`, pas celui de JPA) : même valeur que dans H2.
- **TODO 1.3** Annoter les champs avec `@Field` : `numeroFiscal` = Keyword, `montant` = Integer, `pdfUrl` = Keyword, `annee` = Integer.
- **TODO 1.4** Faire étendre `ElasticsearchRepository<DuplicataDocument, Long>` à `DuplicataElasticRepository` (aucune implémentation à écrire).
- **TODO 1.5** Dans `DuplicataService`, activer `getDocumentById` et `getDocuments` (code fourni en commentaire) : possible seulement après le TODO 1.4, c'est pourquoi le starter démarre avant.

Redémarrer l'application, puis Postman *01* : « Mapping de l'index duplicatas ».

**Résultat attendu** : `numeroFiscal` et `pdfUrl` en `keyword`, `montant` et `annee` en `integer`.

**Question** : quelle ressemblance entre `JpaRepository` et `ElasticsearchRepository` ?

## Exercice 2 — Indexation et consultation

**Classe** : `DuplicataService.createDuplicata` (la conversion `toDocument` et les contrôleurs sont fournis).

- **TODO 2.1** Après la sauvegarde dans H2, indexer le document : `elasticRepository.save(toDocument(duplicata))` (utiliser le duplicata sauvegardé, qui porte son identifiant).
- Postman, dossier *02*, dans l'ordre :
  1. créer le duplicata 1 (montant 2500) puis le duplicata 2 (montant 6000) ;
  2. rafraîchir l'index ;
  3. consulter le duplicata dans H2, puis son document via Spring Boot, puis via Elasticsearch (`GET /duplicatas/_doc/{id}`) ;
  4. lister les documents.

**Résultat attendu** : le document a le même id et les mêmes valeurs que le duplicata ; la liste contient 2 documents ; un id inconnu donne 404.

**Visibilité** : Elasticsearch est proche du temps réel ; un document tout juste indexé n'apparaît dans une recherche qu'après un rafraîchissement de l'index (`_refresh`).

**Question** : pourquoi faut-il sauvegarder dans H2 avant d'indexer ?

## Exercice 3 — Requêtes dérivées et `@Query`

**Classes** : `DuplicataElasticRepository`, `DuplicataService`.

- **TODO 3.1** Ajouter deux méthodes dérivées : `findByNumeroFiscal(String)` et `findByMontantGreaterThan(int)`, retournant `List<DuplicataDocument>`.
- **TODO 3.2** Ajouter `rechercherParMontant(int montant)` avec `@Query` (`org.springframework.data.elasticsearch.annotations.Query`) et une requête JSON `range` sur `montant` (`"gt": ?0`).
- **TODO 3.3** Les appeler dans les trois méthodes du service.
- Postman, dossier *03*.

**Résultats attendus** (index contenant uniquement les deux duplicatas créés) :

| Requête | Résultat |
|---|---|
| numéro fiscal `1000000000001` | 2 documents |
| montant > 4500 | 1 document (6000) |
| `@Query` montant > 4500 | même résultat que la méthode dérivée |

**Question** : en quoi le `@Query` d'Elasticsearch diffère-t-il de celui de JPA ?

---

## À retenir

H2 est la source de vérité. Elasticsearch contient une copie destinée à la recherche. Les deux écritures sont indépendantes. Une transaction JPA ne garantit pas l'atomicité des écritures dans Elasticsearch. En production, il faut prévoir une stratégie de synchronisation et de reprise en cas d'échec.
