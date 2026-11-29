# Organisation des tests

- `unit/service` : tests unitaires des services.
- `unit/validation` : tests unitaires des validateurs.
- `integration/controller` : tests de couche Web MVC avec MockMvc et Spring Security.
- `integration/application` : test de démarrage du contexte Spring Boot.

Les 4 classes et les 22 tests existants sont conservés. Les imports vers les classes de production restent dans leurs packages d'origine. Aucun code de production ni configuration Maven n'a été modifié.

Exécuter depuis le dossier contenant `pom.xml` :

```powershell
.\mvnw.cmd clean test
```

Rapport JaCoCo : `target/site/jacoco/index.html`.
