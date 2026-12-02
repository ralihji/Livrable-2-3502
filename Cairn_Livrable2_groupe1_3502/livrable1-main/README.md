# Cairn — Livrable 2 (version de travail)
Java 21. Depuis car-hms : `./gradlew test` (Windows : `./gradlew.bat test`).
Les interfaces et DTO du livrable 1 sont conservés. Les onze opérations sont implémentées dans Commands.kt. Les dépôts et fabriques sont des ports ; les doubles de test sont dans ContractSupport.kt.
## État réel
- Compilation Kotlin du domaine, des commandes et du fixture réussie hors Gradle.
- Gradle non exécuté jusqu'aux tests : téléchargement impossible (DNS).
- Définitions Cucumber partielles : fermeture et annulation de randonnée. Les autres contrats originaux sont conservés mais leurs étapes restent à implémenter. La suite complète ne doit pas être considérée verte.
- Trois tests JUnit supplémentaires. Workflow manuel fourni, non exécuté ; aucun bonus TDD revendiqué.
- Conception à rapprocher du rapport Word et de la solution de référence non fournie. Les façades actuelles exposent des ports ; déplacer les règles métier des commandes vers les agrégats/façades pour une séparation tactique plus stricte.
- Hypothèses : niveaux ordonnés facile/modéré/difficile/très difficile, date limite inclusive pour inscription, saisons simplifiées, horloge injectée, identifiants fournis par fabrique. Le stub de mot de passe est exclusivement réservé aux tests. Authentification réelle et persistance prévues au livrable 3.
