# Récapitulatif — Projet Spring Batch

## Sommaire

- [Structure du projet](#structure-finale-du-projet)
- [Les 7 étapes du projet](#les-7-étapes-du-projet)
- [Flux de données](#flux-de-données)
- [Problèmes rencontrés et solutions](#problèmes-rencontrés-et-solutions)

### Structure finale du projet

```text
src/
└── main/
    ├── java/com/dom/batchdemo/
    │   ├── BatchDemoApplication.java   # point d'entrée + JobLauncher
    │   ├── model/
    │   │   └── Student.java            # modèle avec nom, email, note
    │   └── batch/
    │       ├── StudentProcessor.java   # filtre les notes hors [0, 20]
    │       └── BatchConfig.java        # Reader + Writer + Step + Job
    └── resources/
        ├── application.properties      # config H2 + Spring Batch
        ├── students.csv                # 6 étudiants dont 2 invalides
        └── schema.sql                  # CREATE TABLE student
```

### Les 7 étapes du projet

| Étape               | Fichier(s)                                                     | Ce qu'on a fait                                      |
|---------------------| -------------------------------------------------------------- | ---------------------------------------------------- |
| 1 - Setup Maven     | pom.xml                                                        | Dépendances spring-batch, h2, jdbc + encoding UTF-8  |
| 2 - Modèle & config | Student.java, schema.sql, application.properties, students.csv | Modèle métier, table BDD, données d'entrée           |
| 3 - Reader          | BatchConfig.java                                               | FlatFileItemReader lit le CSV ligne par ligne        |
| 4 - Processor       | StudentProcessor.java                                          | ItemProcessor filtre notes invalides (retourne null) |
| 5 - Writer          | BatchConfig.java                                               | JdbcBatchItemWriter insère en base via SQL nommé     |
| 6 - Step & Job      | BatchConfig.java                                               | chunk(3) assemble Reader → Processor → Writer        |
| 7 - Lancement       | BatchDemoApplication.java                                      | JobLauncher.run() déclenche le batch                 |

### Flux de données

```text
students.csv (6 lignes)
        │
        ▼
  FlatFileItemReader        <- lit 3 par 3 (chunk)
        │
        ▼
  StudentProcessor          <- Bob (22.0) ✗  Diana (-3.0) ✗
        │
        ▼
  JdbcBatchItemWriter       <- INSERT dans table STUDENT
        │
        ▼
  BDD H2 : 4 étudiants validé
  Alice(15.5) Charlie(12.0) Eve(18.0) Frank(9.5)
``` 

### Problèmes rencontrés et solutions

| Erreur                               | Cause                                                  | Solution                                              |
| ------------------------------------ | ------------------------------------------------------ | ----------------------------------------------------- |
| MalformedInputException              | Mauvais encodage application.properties                | Retaper sans copier-coller + UTF-8 dans pom.xml       |
| annotationProcessorPath version null | Lombok sans version explicite                          | Configurer maven-compiler-plugin + <lombok.version>   |
| JdbcSQLSyntaxErrorException          | Accolades {} au lieu de parenthèses () dans schema.sql | Corriger le SQL                                       |
| Console H2 inaccessible              | App s'arrête après le batch                            | Ajouter spring-boot-starter-web                       |
| JDK 25 incompatible                  | Spring Boot 3.2.4 certifié Java 17/21                  | Passer à OpenJDK 21 dans IntelliJ                     |