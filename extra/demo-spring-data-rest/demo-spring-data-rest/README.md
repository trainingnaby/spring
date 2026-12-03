# Démo Spring Data REST — Duplicatas

Java 21, Spring Boot 3.5.3, Maven, H2. Aucun contrôleur ni service.

## Démarrer

```bash
./mvnw spring-boot:run
# ou mvn spring-boot:run
```
Sous Windows : `mvnw.cmd spring-boot:run`. Le wrapper nécessite Internet au premier lancement. Arrêter les autres TP utilisant le port 8080.

Importer `requests.postman_collection.json` dans Postman. Les données sont réinitialisées à chaque démarrage. Console H2 : http://localhost:8080/h2-console, JDBC URL `jdbc:h2:mem:duplicatas`, utilisateur `sa`, mot de passe `sa`.

## Démonstration

1. GET http://localhost:8080/api : découvrir les liens HAL.
2. GET `/api/duplicatas` : `_embedded.duplicatas`, `_links`, `page`. Six éléments, deux pages de trois.
3. GET `/api/duplicatas?page=0&size=2&sort=montant,desc` : trois pages, premiers montants 9500 et 8000.
4. GET `/api/duplicatas/1` : ressource et lien `self`. L'identifiant figure normalement dans l'URL plutôt que dans les attributs JSON.
5. GET `/api/duplicatas/search` : liens des recherches exposées. `findByAnnee` est masquée par `@RestResource(exported=false)` mais reste utilisable en Java.
6. GET `/api/duplicatas/search/parNumeroFiscal?numeroFiscal=1000000000003` : deux résultats.
7. GET `/api/duplicatas/search/montantSuperieur?min=4500` : trois résultats.
8. GET `/api/duplicatas/search/parAnnee?annee=2024` : trois résultats, requête JPQL.
9. GET `/api/duplicatas/1?projection=resume` : uniquement les deux attributs de la projection, plus les liens HAL.
10. Exécuter le dossier CRUD Postman dans l'ordre : POST (201), GET (200), PATCH (200), PUT (200), DELETE (204), GET (404). Le POST mémorise automatiquement l'en-tête Location dans `createdUrl`.

Exemple de création :
```http
POST /api/duplicatas
Content-Type: application/json

{"numeroFiscal":"1000000000005","montant":3000,"annee":2024}
```

## À retenir

- `JpaRepository` fournit les opérations de persistance.
- Spring Data REST expose automatiquement les repositories et leurs recherches.
- `@RepositoryRestResource` personnalise le chemin et la relation HAL.
- `@RestResource` personnalise ou masque une recherche.
- `@Projection` fournit une représentation partielle, pas une protection de sécurité.
- HAL représente les ressources et leurs liens ; Spring Data REST utilise Spring HATEOAS.

## Limites volontaires

Aucune règle métier, validation, authentification ou autorisation. Les écritures sont volontairement exposées pour la démonstration locale. Ne pas déployer cette application telle quelle. Dans le fil rouge, les écritures passent par le service métier et l'exposition Data REST est limitée à la lecture. L'année est un Integer pour simplifier cet exemple autonome.
