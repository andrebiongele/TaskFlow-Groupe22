# TaskFlow — Construction et gestion des dépendances

## 1. Objectif

Le volet B du mini-projet 2 consiste à automatiser la construction de TaskFlow avec Maven, à standardiser l'organisation des sources et à permettre la reconstruction de l'application depuis un clone propre.

## 2. Prérequis

| Composant | Version |
|---|---|
| Java JDK | 21 |
| Maven | 3.10.2 |
| Maven Wrapper | 3.3.4 |
| Encodage | UTF-8 |

Une installation locale de Maven n'est pas nécessaire grâce au Maven Wrapper.

Une connexion Internet est nécessaire lors des téléchargements initiaux.

## 3. Coordonnées Maven

- GroupId : `ca.inf1763.equipe22`
- ArtifactId : `taskflow`
- Version : `1.1.0-SNAPSHOT`
- Packaging : `jar`

La version SNAPSHOT représente la version de développement du mini-projet 2.

## 4. Organisation du projet

```text
TaskFlow-Groupe22/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   └── main/
│       ├── java/
│       │   └── taskflow/
│       └── resources/
├── docs/
├── verification/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md
```

Les huit fichiers Java ont été déplacés vers `src/main/java/taskflow/` à l'aide de `git mv`, sans modification de leur contenu.

## 5. Configuration des plugins Maven

| Plugin | Version | Responsabilité |
|---|---|---|
| maven-clean-plugin | 3.4.1 | Nettoyage du build |
| maven-resources-plugin | 3.3.1 | Gestion des ressources |
| maven-compiler-plugin | 3.13.0 | Compilation Java 21 |
| maven-surefire-plugin | 3.5.2 | Exécution des tests configurés |
| maven-jar-plugin | 3.4.2 | Construction du JAR |

Les versions des plugins sont explicitement définies dans le fichier pom.xml.

## 6. Construction de l'application

### macOS et Linux

```bash
./mvnw clean package
```

### Windows

```powershell
.\mvnw.cmd clean package
```

L'artefact généré à ce stade est :

```text
target/taskflow-1.1.0-SNAPSHOT.jar
```

## 7. Exécution de l'application

```bash
java -cp target/taskflow-1.1.0-SNAPSHOT.jar taskflow.Main
```

Cette commande doit être exécutée depuis la racine du projet.

Le fichier de persistance `data/tasks.properties` est résolu relativement au répertoire de travail.

Le JAR exécutable autonome sera configuré dans le volet D.

## 8. Gestion des fichiers générés

Les répertoires `target/` et `logs/`, les fichiers `.class` et les fichiers système `.DS_Store` sont exclus du versionnement.

Les scripts Maven Wrapper et leur configuration sont conservés dans Git.

Le script `mvnw` possède le mode Git exécutable `100755`.

## 9. Vérification de non-régression

```bash
./verification/rejouer.sh
```

Le script construit désormais l'application avec Maven Wrapper avant d'exécuter les huit scénarios historiques.

Chaque scénario utilise un environnement temporaire indépendant.

Les tests fonctionnels sont exécutés par ce script et non par Maven Surefire.

Résultat :

- Build Maven : réussi.
- Scénarios réussis : 8.
- Scénarios échoués : 0.

## 10. Vérification depuis un clone propre

Un clone indépendant de la branche `build/b-migration-maven` a été créé dans un dossier temporaire.

Les opérations suivantes ont été vérifiées :

- Construction de l'application avec Maven Wrapper.
- Génération de l'artefact JAR.
- Exécution des huit scénarios de non-régression.
- Absence de modifications signalées par `git status --short` après les vérifications.

Résultat : 8 scénarios réussis et 0 échec.

Environnement de validation : macOS ARM64, Java 21.0.9, Maven 3.10.2.

Cette vérification confirme la reconstruction depuis un clone propre sur la machine de développement. Elle utilise toutefois le cache Maven local existant.

## 11. Traçabilité des transformations

| Commit | Description |
|---|---|
| `2dc451f` | Suppression du fichier TaskProperties obsolète |
| `164c829` | Migration des sources vers la structure standard Maven |
| `96520cb` | Configuration de Maven et Maven Wrapper pour Java 21 |
| À compléter | Intégration de Maven Wrapper au filet de sécurité |

## 12. Gestion des dépendances externes — Volet C

### 12.1 Journalisation (SLF4J et Logback)

La journalisation applicative repose sur la façade **SLF4J** et l'implémentation **Logback**, compatibles avec Java 21 :

| Dépendance | Type | Scope | Rôle |
|---|---|---|---|
| `ch.qos.logback:logback-classic:1.5.16` | Directe | `compile` | Implémentation concrète du moteur de journalisation chargée à l'exécution |
| `ch.qos.logback:logback-core:1.5.16` | Transitive | `compile` | Noyau de gestion des appenders et encodeurs Logback |
| `org.slf4j:slf4j-api` | Transitive | `compile` | Façade utilisée dans les classes Java (`Logger` et `LoggerFactory`) pour découpler le code du moteur sous-jacent |

#### Configuration (`src/main/resources/logback.xml`)

- **Destination :** `FileAppender` configuré sur `logs/taskflow.log` en encodage `UTF-8` (mode ajout). Aucun `ConsoleAppender` n'est actif afin de ne pas altérer la sortie standard contrôlée par le filet de sécurité.
- **Format des entrées :** `%d{yyyy-MM-dd HH:mm:ss.SSS} [%-5level] %logger{36} - %msg%n`.
- **Niveau racine :** `INFO` (enregistre les événements `INFO`, `WARN` et `ERROR`).
- **Confidentialité :** seuls les identifiants numériques (`id`) et compteurs de tâches sont journalisés ; aucun titre de tâche ni donnée personnelle n'est enregistré.

### 12.2 Export Excel (Apache POI — à compléter)

La dépendance Apache POI (`poi-ooxml`), la passerelle `log4j-to-slf4j` ainsi que l'analyse complète de l'arbre des dépendances et de la taille de l'artefact seront ajoutées lors de l'intégration de l'export Excel.

## 13. Conclusion

La migration Maven standardise la structure du projet et automatise sa construction. Les huit scénarios historiques réussissent après la migration, ce qui confirme la conservation des comportements vérifiés.