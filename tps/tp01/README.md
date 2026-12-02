# TP 01 — Spring Framework et Spring Boot avancé

Application de génération de duplicatas d'impôts (en mémoire, sans base de données, sans vrai PDF).

## Objectifs

Reprendre le socle du TP « Spring classique » puis aborder : résolution des dépendances, profils, configuration typée, cycle de vie et scopes, événements, AOP, proxies, auto-configuration et Actuator.

| Exercices | Nature |
|---|---|
| 1 et 2 | **Rappels** et transition (les anciens stagiaires vont vite) |
| 3 à 9 | **Cœur du TP** (notions avancées) |
| 5.4 et 5.5 | **Approfondissement facultatif** (listener asynchrone) |

## Prérequis

- Java 21, Maven 3.9+, Postman, IntelliJ IDEA ou Eclipse.
- Importer `starter/` comme projet Maven. Vous travaillez **uniquement dans `starter/`**.
- Importer `requests.postman_collection.json` dans Postman (variable `baseUrl = http://localhost:8080`).
- Les `TODO x.y` du code correspondent exactement aux étapes `x.y` de cet énoncé. Dans l'IDE, ouvrez la vue « TODO » pour les lister.

## Démarrage

Le profil par défaut est `dev` (`spring.profiles.default=dev`). Port : 8080.

```bash
cd starter
mvn spring-boot:run
```

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--duplicata.montant-max=0"
```

```bash
DUPLICATA_PDFBASEURL=http://exemple.test/docs/ mvn spring-boot:run
```

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--debug
```

Une fois le projet packagé (`mvn package`), les mêmes options existent avec `java -jar target/tp01-starter-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`.

## Point de départ (ce que contient le starter)

- Modèle : `Addresse`, `AppUser`, `Duplicata`. Services : `UserService`, `DuplicataService`, `DummyDuplicatas` (profil `dev`).
- Un seul contrôleur, `DemoControlleur` (`/api/...`). Les corps JSON de création sont des `Duplicata` (seuls `numeroFiscal`, `montant`, `annee` sont lus).
- `UserException` et `DuplicataException` sont des exceptions non vérifiées ; elles produisent un HTTP 400 avec le message.
- Des squelettes (`PdfUrlGenerator`, `PdfAutoConfiguration`, listeners, `@Chronometre`, `ChronometreDemo`…) sont fournis pour que le projet compile et démarre en `dev`.
- Au départ : `/api/demo/proxy` retourne `false`, `/api/demo/corrige` retourne un texte `TODO 7.1`, et **le démarrage en `prod` échoue** (voir exercice 8).

---

# PARTIE A — Rappels

## Exercice 1 — Reprise du projet et injection de dépendances *(rappel)*

**Objectif** : revoir IoC et injection, comprendre le découplage, tester un service sans Spring.

**Classes** : `DuplicataService`, `DummyDuplicatas`, `UserService`, `DuplicataServiceTest`, `UserServiceTest`.
**Annotations** : `@Service`, `@Autowired`, (constructeur unique).

**Tâches**
- **1.1** Remplacer les `@Autowired` sur attributs par une injection par constructeur (attributs `final`).
- **1.2** `UserService` : créer trois utilisateurs fictifs (numéros fiscaux `AAA`, `BBB`, `CCC`) dans une collection initialisée au démarrage ; `findByNumeroFiscal` cherche dans cette collection et lève `UserException` si le numéro est inconnu. Pas de repository.
- **1.3** `DuplicataServiceTest` : test unitaire avec Mockito, **sans** `@SpringBootTest` (mock de `UserService`, service créé avec `new`).
- **1.4** `UserServiceTest` : un numéro fiscal inconnu lève `UserException`.

**Postman** : dossier *01*.
**Résultat attendu** : `GET /api/users/AAA` → 200 ; `GET /api/users/ZZZ` → 400 `User not found` ; création avec `ZZZ` → 400 ; `mvn test` passe.

**Questions**
1. Qui instancie les services ?
2. Pourquoi préférer l'injection par constructeur ?
3. Pourquoi un service Spring peut-il être testé sans Spring ?
4. Quelle différence entre injection de dépendances et inversion de dépendances ?

**Piège** : avec un `@Mock` non configuré, Mockito retourne `null` ; pour provoquer une exception, utilisez `when(...).thenThrow(...)`.

## Exercice 2 — Plusieurs implémentations d'une interface *(rappel / transition)*

**Objectif** : résolution des dépendances, `@Primary`, `@Qualifier`, principe ouvert/fermé.

**Classes** : `PdfUrlGenerator` (une méthode), `LocalPdfUrlGenerator`, `RemotePdfUrlGenerator`, `PdfAutoConfiguration`, `DuplicataService`.
**Annotations** : `@Component`, `@Primary`, `@Qualifier`.

Ces manipulations sont **temporaires** : la configuration finale (profils + auto-configuration) est celle des exercices 3 et 8.

**Tâches**
- **2.1** `DuplicataService` : injecter `PdfUrlGenerator` et l'utiliser à la place de l'URL construite « en dur ».
- **2.2** Mettre temporairement en commentaire le `@Bean` de `PdfAutoConfiguration` (on y reviendra à l'exercice 8).
- **2.3** Déclarer les deux implémentations comme beans (`@Component` sur `LocalPdfUrlGenerator`, et `@Component` déjà présent sur `RemotePdfUrlGenerator` dont vous commentez `@Profile("prod")`). Démarrer et **lire l'erreur** (deux candidats).
- **2.4** Résoudre avec `@Primary` sur `LocalPdfUrlGenerator`. Vérifier `GET /api/demo/generateur`.
- **2.5** Retirer `@Primary`, utiliser `@Qualifier` sur le paramètre de `DuplicataService`. Comparer ce que renvoient `/api/demo/generateur` et le `pdfUrl` d'un duplicata créé.
- **2.6** Revenir à l'état de départ (retirer `@Component`, `@Primary`, `@Qualifier`, restaurer `@Profile("prod")` et `@Bean`).

**Postman** : dossier *02*.
**Résultat attendu** : une erreur `NoUniqueBeanDefinitionException` en 2.3 ; le générateur choisi change selon l'annotation.

**Questions**
1. Que liste le message d'erreur de 2.3 ?
2. Quelle différence entre `@Primary` et `@Qualifier` ? Qui décide, dans chaque cas ?
3. En quoi ce découpage illustre-t-il le principe ouvert/fermé ?

**Piège** : en dernier recours Spring compare le **nom du paramètre** au nom du bean. Un paramètre nommé comme un bean peut masquer un conflit.

---

# PARTIE B — Notions avancées

## Exercice 3 — Profils et configuration externalisée

**Objectif** : `@Profile`, `@ConfigurationProperties`, validation de la configuration.

**Classes** : `DuplicataProperties`, `DuplicataService`, `LocalPdfUrlGenerator`, `RemotePdfUrlGenerator`.
**Annotations** : `@Profile`, `@ConfigurationProperties`, `@Validated`, `@NotBlank`, `@Positive`.
**Fichiers** : `application.properties`, `application-dev.properties`, `application-prod.properties` (propriétés `duplicata.pdf-base-url` et `duplicata.montant-max`).

**Tâches**
- **3.1** Première version (temporaire) : `@Component` + `@Profile("dev")` sur le local, `@Profile("prod")` sur le distant, `@Bean` de `PdfAutoConfiguration` en commentaire. Démarrer en `dev` puis en `prod`.
- **3.2** `DuplicataProperties` : valider (URL non vide, montant maximal strictement positif).
- **3.3** `DuplicataService` : injecter `DuplicataProperties` (par constructeur) et lever `DuplicataException` si `montant > montantMax`.
- **3.4** Les deux générateurs utilisent `getPdfBaseUrl()`.
- **3.5** Retirer les annotations temporaires de 3.1 et restaurer le `@Bean`.

**Tests à faire**
1. Démarrage en `dev`. 2. Démarrage en `prod`. 3. Modifier l'URL dans `application-dev.properties`. 4. Démarrer avec `--duplicata.montant-max=0` (échec attendu avec un message clair). 5. Remplacer l'URL par une variable d'environnement (voir « Démarrage »).

**Postman** : *01* (montant trop élevé), *02*.
**Résultat attendu** : limite de 100000 en `dev`, 50000 en `prod` ; `pdfUrl` selon le profil ; erreur de binding avec la configuration invalide.

**Questions**
1. Dans quel ordre Spring lit-il fichier, profil, variable d'environnement, argument ?
2. Quel est l'intérêt d'une classe typée par rapport à `@Value` ?
3. Que se passe-t-il au démarrage si la validation échoue ?

**Piège** : sans `@Validated`, les contraintes sont ignorées sans aucun message.

## Exercice 4 — Cycle de vie et scopes des beans

**Objectif** : cycle de vie, singleton/prototype, prototype dans un singleton, `ObjectProvider`.

**Classes** : `DummyDuplicatas`, `GenerationContext`, `ScopesDemo`.
**Annotations** : `@PostConstruct`, `@PreDestroy`, `@Profile("dev")`, `@Scope("prototype")`, `ObjectProvider`.

**Tâches**
- **4.1** `DummyDuplicatas` : afficher un message dans `@PostConstruct` et ajouter une méthode `@PreDestroy` qui affiche un message (observer l'arrêt avec Ctrl+C). En `prod`, la classe n'existe pas ; les utilisateurs restent disponibles car ils sont créés par `UserService`.
- **4.2** `GenerationContext` : bean prototype (UUID généré à la création).
- **4.3** `ScopesDemo` : injecter un `ObjectProvider<GenerationContext>` et ajouter deux acquisitions.

**Postman** : dossier *03* (appeler deux fois).
**Résultat attendu** : `singleton1 = singleton2` ; `prototypeInjecte1 = prototypeInjecte2` et inchangé d'un appel à l'autre ; `objectProvider1 ≠ objectProvider2`.

**Questions**
1. Combien de fois Spring crée-t-il un singleton ?
2. Un singleton est-il automatiquement thread-safe ?
3. Pourquoi le prototype injecté n'est-il pas renouvelé ?
4. Que permet `ObjectProvider` ?

**Piège** : `@PreDestroy` n'est jamais appelé sur un bean prototype.

## Exercice 5 — Événements Spring

**Objectif** : `ApplicationEventPublisher`, `@EventListener`, synchrone vs asynchrone.

**Classes** : `DuplicataCreatedEvent` (fourni, un `record`), `DuplicataService`, `DuplicataLogListener`, `DuplicataCompteurListener`, `DuplicataAsyncListener`, `Application`.
**Annotations** : `@EventListener`, `@EnableAsync`, `@Async`.

**Tâches**
- **5.1** `DuplicataService` : injecter `ApplicationEventPublisher` et publier l'événement après la création réussie.
- **5.2** Afficher le nom du thread dans le service.
- **5.3** Rendre actifs les deux listeners avec `@EventListener` ; afficher le nom du thread.
- Manipulations (sans TODO) : créer un duplicata et observer la console ; provoquer **temporairement** une exception dans un listener, observer la réponse HTTP, puis la retirer.
- **5.4** *(facultatif)* `DuplicataAsyncListener` : ajouter `@Component` et `@EventListener`, créer un duplicata, mesurer la durée dans Postman (~1 s).
- **5.5** *(facultatif)* `@EnableAsync` sur `Application` et `@Async` sur le listener ; comparer threads et durée.

Ne pas afficher de données personnelles (numéro fiscal, adresse) dans les logs.

**Postman** : dossier *04*.
**Résultat attendu** : mêmes noms de thread pour service et listeners synchrones (`http-nio-...`) ; exception dans un listener synchrone → l'appel HTTP échoue (500) ; listener `@Async` → thread `task-1` et réponse rapide.

**Questions**
1. Pourquoi un listener synchrone peut-il faire échouer la requête ?
2. Les événements Spring sont-ils une file de messages persistante ? Que se passe-t-il à l'arrêt de l'application ?
3. Quelle différence entre `@Async` et un listener synchrone pour le client HTTP ?

**Piège** : les événements publiés pendant le démarrage (par exemple depuis `@PostConstruct` de `DummyDuplicatas`) ne sont pas reçus par les méthodes `@EventListener`, qui ne sont enregistrées qu'une fois les singletons créés. Un `@Async` sans `@EnableAsync` s'exécute simplement en synchrone.

## Exercice 6 — Programmation orientée aspect

**Objectif** : préoccupations transversales, annotation personnalisée, `@Aspect`, `@Around`.

**Classes** : `Chronometre`, `ChronometreAspect`, `DuplicataService`.
**Annotations** : `@Target`, `@Retention`, `@Aspect`, `@Around`, `ProceedingJoinPoint`.

**Tâches**
- **6.1** Compléter `@Chronometre` : utilisable sur les méthodes, conservée à l'exécution.
- **6.2** `ChronometreAspect` : intercepter les méthodes annotées, mesurer avec `System.nanoTime()`, exécuter `proceed()`, afficher nom de méthode et durée en ms, retourner le résultat ; les exceptions se propagent (`try/finally`).
- **6.3** Ajouter `@Chronometre` sur `DuplicataService.createDuplicata`.

**Postman** : dossier *05* (et *01* avec un numéro inconnu : la durée est quand même affichée).
**Résultat attendu** : une ligne `[Chronometre] createDuplicata : ... ms` à chaque création.

**Questions**
1. Qu'est-ce qu'un aspect ? Un pointcut ? Un advice ?
2. Pourquoi `@Around` ?
3. Quelle différence entre un appel direct et un appel intercepté ?

**Indice** : l'expression de pointcut `@annotation(...)` cible les méthodes portant une annotation.
**Piège** : oublier `@Retention(RUNTIME)` → l'annotation est invisible à l'exécution, l'aspect ne se déclenche jamais, sans erreur.

## Exercice 7 — Self-invocation et proxies Spring *(obligatoire)*

**Objectif** : comprendre les proxies, pourquoi un appel interne contourne un aspect, et comment corriger. Prépare l'étude de `@Transactional`.

**Classes** : `ChronometreDemo` (fournie), `GenerationDemo`, `DemoControlleur`.

**Tâches**
1. Observer les quatre endpoints **avant** correction : `proxy`, `direct`, `interne`, `corrige`.
2. **7.1** `GenerationDemo` : injecter `ChronometreDemo` par constructeur et appeler sa méthode annotée.

Interdits : auto-injection, `AopContext.currentProxy()`, AspectJ weaving, `ApplicationContext.getBean(...)`.

**Postman** : dossier *06*.
**Résultat attendu** : `/proxy` → `true` ; `/direct` → ligne `[Chronometre] calculer` ; `/interne` → **aucune** ligne ; `/corrige` → ligne `[Chronometre] calculer`.

**Questions**
1. Pourquoi l'appel interne contourne-t-il le proxy ?
2. Pourquoi la présence d'une annotation ne garantit-elle pas l'interception ?
3. Le problème existe-t-il avec `@Transactional` et `@Async` en mode proxy ?
4. Pourquoi la délégation à un autre bean le résout-elle ?

**Indice** : affichez `chronometreDemo.getClass()` et regardez le nom de la classe.

## Exercice 8 — Auto-configuration conditionnelle *(obligatoire)*

**Objectif** : auto-configuration, `@ConditionalOnMissingBean`, back-off, `@ConditionalOnProperty`, rapport de conditions.

**Classes** : `PdfAutoConfiguration` (package `com.autoconfig`, hors du scan de `com.formation`), `LocalPdfUrlGenerator`, `RemotePdfUrlGenerator`, `DuplicataLogListener`, `PdfAutoConfigurationTest`.
**Fichier** : `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.
**Annotations** : `@AutoConfiguration`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`, `@Profile`.

État du starter : le générateur local est créé par l'auto-configuration **sans condition** ; le générateur distant est un bean `@Profile("prod")`.

**Tâches**
1. Démarrer en `dev` ; `GET /api/demo/generateur` → identifier le générateur.
2. Démarrer en `prod` : observer le conflit (deux candidats).
3. **8.1** Ajouter `@ConditionalOnMissingBean(PdfUrlGenerator.class)` dans `PdfAutoConfiguration`.
4. Redémarrer en `prod` : le générateur distant est utilisé.
5. Démarrer avec `--debug` et chercher `PdfAutoConfiguration` dans le rapport ; consulter aussi `/actuator/conditions` (après 9.1).
6. **8.2** `DuplicataLogListener` : activer/désactiver avec `duplicata.notification.enabled`. Désactiver le listener : la création de duplicatas doit continuer.
7. **8.3** `PdfAutoConfigurationTest` : deux tests avec `ApplicationContextRunner` (générateur par défaut créé ; générateur personnalisé qui évince le défaut). Configurer les propriétés nécessaires au contexte de test. Retirer les `@Disabled`.

**Postman** : dossiers *07* et *08*.
**Résultat attendu** : `dev` → `LocalPdfUrlGenerator` ; `prod` → `RemotePdfUrlGenerator` sans `@Primary` ni `@Qualifier` ; condition `PdfAutoConfiguration#pdfUrlGenerator` *matched* en `dev`, *not matched* en `prod`.

**Questions**
1. `@Configuration` vs `@AutoConfiguration` ?
2. Pourquoi placer l'auto-configuration hors du component scanning ?
3. Que signifie le mécanisme de back-off ?
4. Différence entre `@ConditionalOnMissingBean`, `@ConditionalOnProperty` et `@Profile` ?
5. Comment Spring Boot découvre-t-il les auto-configurations ?

**Piège** : avec `@ConditionalOnProperty(havingValue = "true")` et sans `matchIfMissing`, une propriété absente désactive le bean.

## Exercice 9 — Spring Boot Actuator

**Objectif** : endpoints de supervision, métriques applicatives.

**Classes** : `DuplicataCompteurListener`, `application.properties`.
**Annotations / API** : `MeterRegistry`, `Counter`.

**Tâches**
- **9.1** Exposer uniquement `health,info,metrics,conditions` via `management.endpoints.web.exposure.include`.
- **9.2** Dans `DuplicataCompteurListener`, remplacer le compteur par un compteur Micrometer `duplicata.created` obtenu directement du `MeterRegistry`. Pas de deuxième compteur.

Ces endpoints sont réservés à une démonstration locale : dans une vraie application ils doivent être protégés.

**Test**
1. `GET /actuator/metrics/duplicata.created` avant toute création. 2. Créer trois duplicatas valides. 3. Consulter à nouveau. 4. Vérifier +3. 5. `GET /actuator/health`. 6. `GET /actuator/conditions`.

**Postman** : dossiers *04* et *08*.
**Résultat attendu** : `COUNT` passe de 0 à 3 (les duplicatas de `DummyDuplicatas` ne sont pas comptés, voir le piège de l'exercice 5).

**Questions**
1. Pourquoi ne pas exposer tous les endpoints en production ?
2. À quoi sert `/actuator/conditions` ?
3. Pourquoi réutiliser le listener de l'exercice 5 plutôt que compter dans le service ?