# TP 09 — Spring Batch : export SQL vers fichier texte

Java 21, Spring Boot 3.5.3, Spring Batch 5.2, Spring JDBC, H2 sur disque, port 8082. Aucun job ne démarre tout seul : tout se lance depuis Postman (`requests.postman_collection.json`, variables `baseUrl`, `runId`, `executionId`, `exportExecutionId`).

```bash
cd starter
mvn spring-boot:run
```

Console H2 : http://localhost:8082/h2-console, JDBC URL `jdbc:h2:file:./data/batchdb`, `sa` / `sa`.

# Partie 1 — TP stagiaires

## Données

Au démarrage, `DonneesInitiales` charge `duplicatas.csv` dans la table `DUPLICATA` si elle est vide (idempotent, sans Spring Batch). Vérification dans Postman, dossier *01* : **1000** duplicatas, dont **552** avec un montant supérieur à 4500 (chiffres vérifiés sur le fichier réel). Les `numeroFiscal` sont des prénoms, non uniques.

## Le traitement

```
Base H2 -> JdbcCursorItemReader -> ItemProcessor -> FlatFileItemWriter -> output/duplicatas-export.txt
           (lit, 1 objet Java      (Duplicata ->      (écrit les lignes
            par ligne SQL)          ligne de texte)    reçues par chunks)
```

`exportJob` contient un seul Step, `exportStep`, en chunks de 100 : lire, transformer, écrire le groupe, valider la transaction du chunk, passer au groupe suivant. Le Job est lancé par un `JobLauncher` avec un paramètre `runId`, et `JobRepository` enregistre l'exécution dans les tables `BATCH_*`.

## Les quatre TODO (classe `ExportJobConfig`, ≈ 10 lignes)

1. **TODO 1, reader** : compléter la requête SQL avec `WHERE montant > 4500` pour ne lire que les duplicatas à exporter. Le mapping SQL vers Java est fourni.
2. **TODO 2, processor** : retourner `numeroFiscal + ";" + montant + ";" + annee` (ex. `Maurene;6834;2018`). Un processor peut transformer, enrichir, valider ou filtrer (retourner `null`) ; il est facultatif dans un Step. Le writer est fourni.
3. **TODO 3, step** : remplacer le tasklet provisoire par `.<Duplicata, String>chunk(100, transactionManager)`, `.reader(exportReader)`, `.processor(exportProcessor)`, `.writer(exportWriter)`, puis `.build()`.
4. **TODO 4, job** : démarrer le job avec `exportStep` : remplacer `.start(finalisationStep)` par `.start(exportStep)` et retirer le paramètre `finalisationStep` (step provisoire d'une démonstration). Un Job est la définition du traitement ; un Step en est une étape.

## Lancement et vérification

1. Redémarrer l'application, puis dans Postman : *4. Lancer exportJob* (`POST /api/batch/export?runId=1`) puis *5. Statistiques de l'exécution*.
2. Vérifier `status` = `COMPLETED`, `readCount` = `writeCount` = **552**, `commitCount` = 6 (5 chunks de 100, un de 52).
3. Ouvrir `output/duplicatas-export.txt` : **552 lignes** `numeroFiscal;montant;annee`, première ligne `Maurene;6834;2018`, égal au résultat de *3. Nombre de duplicatas à exporter*.
4. Si l'export a été lancé avant la fin des TODO, `runId=1` est déjà terminé : changer la variable `runId` (2) ou réinitialiser.

**Questions** : (1) Quelle est la responsabilité respective du Reader, du Processor et du Writer ? (2) Quel est l'intérêt de traiter les données par chunks ?

# Partie 2 — Démos (code fourni, utilisables depuis le starter)

Classe à ouvrir : `DemoJobsConfig` (toutes les démos), sauf mention contraire. Requêtes : dossier *02 - Démonstrations formateur*. Les démos 1 à 4 utilisent `runId={{$timestamp}}` : rejouables à volonté.

| Démo | Notion | À montrer | Résultat attendu |
|---|---|---|---|
| 01 Tasklet et séquentiel | Tasklet, `.start().next().next()` | `sequentialDemoJob` | Logs `[D1]` : préparation, traitement, finalisation ; 3 steps `COMPLETED` |
| 02 Conditionnel | transitions `on().to().from()`, `ExitStatus` | `conditionalDemoJob`, `verificationTasklet` | `resultat=OK` : log `[D2] Chemin NOMINAL` ; `resultat=KO` : `Chemin ALTERNATIF`, `verificationStep` avec exitCode `KO` |
| 03 Parallèle | `FlowBuilder`, `split()`, `TaskExecutor` | `parallelDemoJob`, `stepParallele` | Logs `[D3]` : `stepA` (flow-1) et `stepB` (flow-2) démarrent ensemble, finissent 2 s plus tard |
| 04 Retry | `faultTolerant().retry().retryLimit(3)` | `retryStep`, `RetryProcessor` | Logs `[D4]` : erreur sur l'élément 3, nouvelle tentative, réussite ; `rollbackCount` 1 |
| 05 Arrêt et redémarrage | `JobOperator`, `ExecutionContext` | `stopRestartStep` ; `BatchInfraConfig` (lanceur asynchrone, `asyncJobOperator`) | voir ci-dessous |
| 06 JobInstance et métadonnées | `JobExplorer`, `JobInstance`, tables `BATCH_*` | `BatchService.decrire` ; console H2 | statistiques de l'export ; relance de `runId=1` : **409** |

- **Séquentiel / conditionnel** : `BatchStatus` est l'état technique (`COMPLETED`, `FAILED`...) ; `ExitStatus` est un code de sortie personnalisable, sur lequel portent les transitions.
- **Retry et skip** (à dire, non démontré) : retry rejoue le même élément après une erreur passagère ; skip abandonne l'élément fautif et continue. Dans le log, le chunk `[3, 4]` est rejoué après l'erreur.
- **05, pas à pas** : *1. Lancer* (réponse immédiate `STARTING`, 30 duplicatas par chunks de 5, 18 s au total, logs `[D5]`) ; *2. Consulter* (`STARTED`) ; *3. Demander l'arrêt* (`STOPPING`, effectif à la fin du chunk en cours, arrêt coopératif) ; *4. Vérifier* `STOPPED` (`readCount` multiple de 5) ; *5. Redémarrer* ; *6. Consulter* : `COMPLETED`, **même `instanceId`, nouvel `executionId`**, `readCount` = éléments restants, les logs `[D5]` reprennent à l'id suivant sans retraiter les chunks validés. Lancer asynchrone un Job et exécuter ses Steps en parallèle sont deux choses différentes.
- **06, métadonnées** : `GET /api/batch/executions/{id}` donne `jobName`, `instanceId`, `executionId`, `status`, `exitCode`, `startTime`, `endTime` et, par Step, `readCount`, `writeCount`, `filterCount`, `commitCount`, `rollbackCount`, `skipCount`. Dans H2 : `BATCH_JOB_INSTANCE` (une ligne par Job et paramètres identifiants), `BATCH_JOB_EXECUTION` (une par tentative), `BATCH_STEP_EXECUTION` (compteurs), `BATCH_STEP_EXECUTION_CONTEXT` (position du reader, base de la reprise). Après un redémarrage de l'application, ces lignes sont toujours là.

## Test JUnit

Classe `ExportJobTest` (dans `correction/` ; `@SpringBootTest`, `@SpringBatchTest`, `JobLauncherTestUtils`) : base H2 en mémoire, 5 duplicatas de test, fichier de sortie temporaire, `exportJob` désigné explicitement. Vérifie `COMPLETED`, 2 lus, 2 écrits, contenu du fichier.

```bash
cd correction
mvn test
```

## Réinitialisation

Arrêter l'application, puis dans `starter/` ou `correction/` :

```bash
rm -rf data output
```

Au redémarrage : base et métadonnées recréées, 1000 duplicatas rechargés, tous les `runId` réutilisables. Les tables `BATCH_*` sont créées une seule fois ; aux démarrages suivants, H2 peut écrire « table existe déjà » dans `data/batchdb.trace.db` (sans effet).
