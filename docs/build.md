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

## 12. Volet C1 — Intégration de la journalisation

### Objectif

L'objectif est d'introduire une journalisation technique permettant de suivre l'exécution de TaskFlow, de détecter les anomalies et de faciliter le diagnostic des erreurs, sans modifier les sorties destinées à l'utilisateur.

### Dépendances Maven

| Dépendance | Version | Type | Scope |
|---|---|---|---|
| slf4j-api | 2.0.20 | Directe | compile |
| logback-classic | 1.6.8 | Directe | runtime |
| logback-core | 1.6.8 | Transitive | runtime |

SLF4J fournit une interface de journalisation indépendante de son implémentation. Logback fournit l'implémentation utilisée lors de l'exécution.

La dépendance logback-core est automatiquement récupérée par Maven.

### Arbre des dépendances

Commande utilisée :

```bash
./mvnw dependency:tree
```

Résultat obtenu :

```text
ca.inf1763.equipe22:taskflow:jar:1.1.0-SNAPSHOT
+- org.slf4j:slf4j-api:jar:2.0.20:compile
\- ch.qos.logback:logback-classic:jar:1.6.8:runtime
   \- ch.qos.logback:logback-core:jar:1.6.8:runtime
```

SLF4J est également une dépendance de Logback Classic, mais Maven retient ici la version déclarée directement dans notre projet.

### Impact sur la taille

| Bibliothèque | Taille approximative |
|---|---:|
| SLF4J API | 69 Kio |
| Logback Classic | 304 Kio |
| Logback Core | 639 Kio |
| Total | 1 012 Kio |

Ces mesures correspondent aux bibliothèques séparées présentes dans target/dependency/. La taille du Fat JAR sera mesurée lors du volet D.

### Configuration

Le fichier src/main/resources/logback.xml définit :

- Un FileAppender.
- Le fichier de destination logs/taskflow.log.
- Un encodage UTF-8.
- Le niveau minimal INFO.
- Un format contenant la date, l'heure, le niveau, la classe et le message.
- La conservation des journaux précédents.

Aucun ConsoleAppender n'est configuré afin de préserver les sorties de la console.

### Répartition des responsabilités

| Classe | Événements journalisés |
|---|---|
| Main | Démarrage, arrêt, nombre de tâches chargées et échec du chargement |
| FileManager | Sauvegardes réussies |
| TaskManager | Identifiants inconnus et anomalies métier |
| ConsoleUI | Erreurs de saisie et échecs de sauvegarde |

Chaque classe instrumentée possède son propre logger.

La journalisation utilise des messages paramétrés lorsque des valeurs doivent être intégrées.

Les titres des tâches ne sont pas volontairement enregistrés dans les messages techniques. Les traces d'exception peuvent toutefois contenir des informations issues des données invalides.

### Gestion du classpath

Le plugin maven-dependency-plugin, version 3.9.0, copie les dépendances nécessaires à l'exécution dans target/dependency/.

La commande de lancement devient, sous macOS et Linux :

```bash
java -cp "target/taskflow-1.1.0-SNAPSHOT.jar:target/dependency/*" taskflow.Main
```

Sous Windows natif, le séparateur du classpath est le point-virgule.

Le script verification/rejouer.sh a également été adapté pour prendre en compte ces bibliothèques.

### Vérifications réalisées

- Construction Maven réussie.
- Huit scénarios historiques réussis.
- Aucun scénario historique échoué.
- Création effective du fichier de journalisation.
- Vérification des journaux INFO, WARN et ERROR.
- Vérification du chargement de données invalides.
- Comparaison de la sortie du scénario de sauvegarde : aucune différence.
- Comparaison des propriétés sauvegardées avec les données historiques normalisées : aucune différence.

Les résultats complémentaires concernant les tâches déjà terminées et les échecs de sauvegarde seront ajoutés après confirmation.

### Conclusion

L'intégration de SLF4J et Logback améliore la capacité de diagnostic de TaskFlow tout en préservant les comportements vérifiés par les scénarios historiques.

## 13. Conclusion

La migration Maven standardise la structure du projet et automatise sa construction. Les huit scénarios historiques réussissent après la migration, ce qui confirme la conservation des comportements vérifiés.