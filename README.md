# Spring Batch Demo

Exercice Spring Batch : importer des étudiants depuis un fichier CSV, filtrer les notes invalides et enregistrer les lignes retenues dans H2.

## Flux de traitement

1. `FlatFileItemReader` lit [students.csv](src/main/resources/students.csv) et ignore l’en-tête.
2. `StudentProcessor` conserve les notes comprises entre 0 et 20 inclus.
3. `JdbcBatchItemWriter` insère les lignes retenues dans la table `student`. La taille des blocs de traitement est de trois.

Le fichier fourni contient six étudiants, dont deux sont écartés. Le [récapitulatif du TP](doc.md) détaille les étapes d’implémentation.

## Lancer le batch

Prérequis : JDK 21. Le wrapper Maven est fourni et la base H2 s’exécute en mémoire.

```bash
bash ./mvnw spring-boot:run
```

Sous Windows : `.\mvnw.cmd spring-boot:run`.

Le point d’entrée lance `importStudentJob` au démarrage. Pour vérifier le résultat, ouvrez [la console H2](http://localhost:8080/h2-console) et renseignez l’URL JDBC `jdbc:h2:mem:batchdb`, l’utilisateur `sa` et un mot de passe vide, selon la [configuration locale](src/main/resources/application.properties). Exécutez ensuite `SELECT * FROM student;`. Les données disparaissent à l’arrêt de l’application.

## Tests

```bash
bash ./mvnw test
```

Le dépôt contient un test de chargement du contexte Spring. Il ne vérifie pas le résultat de l’import.
