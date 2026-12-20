# TaskFlow — Groupe 22

**Version 1.2.0 · Mini-projet 3 : pipeline DevOps complet**

INF1763 — Techniques et outils professionnels de développement logiciel  
Université du Québec en Outaouais · Automne 2026  
Enseignant : Samir Elouasbi

[![CI](https://github.com/andrebiongele/TaskFlow-Groupe22/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/andrebiongele/TaskFlow-Groupe22/actions/workflows/ci.yml)

TaskFlow est une application Java en ligne de commande destinée à organiser des tâches de travail, à suivre leur avancement et à produire des exports Excel et des rapports quotidiens. La version 1.2.0 conserve les fonctionnalités des mini-projets 1 et 2 et ajoute une configuration par environnement, des tests automatisés, une distribution Docker et un pipeline CI/CD.

**Documentation complète :** [Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx) — guide illustré de construction, de configuration, d'exploitation et de contribution.

- [Dépôt GitHub](https://github.com/andrebiongele/TaskFlow-Groupe22)
- [Issues](https://github.com/andrebiongele/TaskFlow-Groupe22/issues) · [Pull requests](https://github.com/andrebiongele/TaskFlow-Groupe22/pulls) · [Tableau de suivi](https://github.com/users/andrebiongele/projects/1/views/1)
- [GitHub Actions](https://github.com/andrebiongele/TaskFlow-Groupe22/actions) · [Images Docker publiques](https://github.com/andrebiongele/TaskFlow-Groupe22/pkgs/container/taskflow)

## 1. Fonctionnalités

Chaque tâche possède un identifiant unique, un titre, une priorité (`BASSE`, `NORMALE` ou `ELEVEE`), une échéance facultative et un statut (`A_FAIRE` ou `TERMINEE`).

```text
========== TASKFLOW ==========
1. Ajouter une tâche
2. Ajouter ou modifier une échéance
3. Sauvegarder les tâches
4. Afficher les tâches
5. Terminer une tâche
6. Modifier la priorité
7. Retirer une échéance
8. Exporter les tâches vers Excel
9. Générer le rapport quotidien
0. Quitter
==============================
```

- **MP1 — Gestion des tâches :** création, consultation, modification des priorités et échéances, terminaison, sauvegarde et rechargement automatique. Les entrées invalides et les identifiants inconnus sont traités; les dates sont saisies au format `AAAA-MM-JJ`.
- **MP2 — Industrialisation :** projet Maven, Fat JAR, refactoring, journalisation et export Excel.
- **MP3 — DevOps :** configuration `dev`, `test` et `prod`, rapport quotidien simulé, JUnit 5 et JaCoCo, Docker, Docker Compose, intégration et livraison continues.

L'option `3` sauvegarde explicitement les tâches. Les modifications non sauvegardées sont perdues à la fermeture de l'application. Les options `8` et `9` ne remplacent pas cette sauvegarde.

## 2. Démarrage rapide

### Prérequis

| Usage | Prérequis |
|---|---|
| Construire et tester depuis les sources | Git, JDK 21, Bash (Git Bash sous Windows) |
| Exécuter un Fat JAR déjà construit | Java 21 |
| Construire et lancer une image locale | Docker Desktop avec Docker Compose, plus les prérequis de construction Maven |
| Installer une image publiée | Docker fonctionnel; aucun JDK, Maven ou dépôt Git nécessaire |

Le Maven Wrapper (`mvnw`, `mvnw.cmd`) permet de construire le projet sans installer Maven globalement. Une connexion réseau est nécessaire pour récupérer les dépendances et images non encore présentes localement.

### Cloner et construire

Dans Bash (Git Bash sous Windows), depuis le dossier où le projet doit être installé :

```bash
git clone https://github.com/andrebiongele/TaskFlow-Groupe22.git
cd TaskFlow-Groupe22
java -version
./mvnw -B clean verify
```

Résultat attendu : Java 21, tests réussis, `BUILD SUCCESS`, rapport JaCoCo et fichier `target/taskflow-1.2.0.jar`.

### Configurer et lancer le Fat JAR

À la racine du dépôt, dans Bash :

```bash
export APP_ENV=dev
read -r -s -p "Clé de test locale RAPPORTS_CLE : " RAPPORTS_CLE
printf '\n'
export RAPPORTS_CLE

java -jar target/taskflow-1.2.0.jar
```

Saisir une clé de test valide fournie hors du dépôt (au moins cinq caractères). La saisie est masquée dans le terminal. Le menu doit s'afficher après le chargement des données. Le fichier `.env` n'est pas chargé automatiquement par une exécution Java directe.

Sous Windows, la construction peut aussi être lancée dans PowerShell avec `.\mvnw.cmd -B clean verify`. Pour les procédures de configuration et de vérification de ce guide, utiliser Git Bash.

Un Fat JAR téléchargé depuis l'artefact GitHub Actions `taskflow-jar` s'exécute avec les mêmes variables d'environnement et la commande `java -jar taskflow.jar` depuis le dossier où il a été extrait.

### Exemple d'utilisation

1. Choisir `1` pour créer une tâche, lui donner un titre, une priorité et éventuellement une échéance.
2. Choisir `4` pour afficher les tâches.
3. Choisir `5` pour terminer une tâche ou `6` pour modifier sa priorité.
4. Choisir `3` pour sauvegarder.
5. Choisir `8` pour exporter vers un classeur XLSX.
6. Choisir `9` pour générer le rapport quotidien.
7. Choisir `0` pour quitter, puis relancer le JAR : les tâches sauvegardées sont rechargées avec leurs identifiants.

La commande `/annuler` est disponible dans les écrans qui la proposent.

## 3. Configuration et secrets (volet B)

La classe `Configuration` charge le fichier de base et celui de l'environnement actif dans `src/main/resources/`. Le même JAR fonctionne dans les trois environnements, sans recompilation.

| Paramètre Java / propriété | Variable d'environnement | Valeur ou rôle | Obligatoire | Secret |
|---|---|---|---|---|
| — | `APP_ENV` | `dev` par défaut; `test` ou `prod` au choix | Non | Non |
| `taskflow.donnees` | `TASKFLOW_DONNEES` | `data/tasks.properties` par défaut | Non | Non |
| `taskflow.exports` | `TASKFLOW_EXPORTS` | `.` (répertoire de travail) par défaut | Non | Non |
| `rapports.url` | `RAPPORTS_URL` | URL définie dans chaque fichier de profil | Non | Non |
| `rapports.cle` | `RAPPORTS_CLE` | Clé fournie au lancement, sans valeur par défaut dans Git | Oui | Oui |

Fichiers : `application.properties`, `application-dev.properties`, `application-test.properties` et `application-prod.properties`. Ils contiennent les valeurs non secrètes.

**Ordre de priorité (pour les propriétés configurables) :** paramètre Java `-D` > variable d'environnement > fichier du profil > fichier de base. Le profil est sélectionné avec `APP_ENV`.

Par exemple, après avoir défini la clé dans l'environnement :

```bash
APP_ENV=test java -Dtaskflow.donnees=data/test-tasks.properties \
  -Dtaskflow.exports=. -jar target/taskflow-1.2.0.jar
```

Une clé absente, vide ou trop courte, ou un profil inconnu, provoque un arrêt au démarrage. Le message d'erreur indique le paramètre à corriger, sans révéler la clé. Pour vérifier l'absence de clé, dans un sous-shell Bash à la racine du dépôt :

```bash
(unset RAPPORTS_CLE; APP_ENV=test java -jar target/taskflow-1.2.0.jar)
```

Résultat attendu : erreur de configuration mentionnant `RAPPORTS_CLE`, sans ouverture du menu.

### Fichier de configuration local

Pour Docker, créer `.env` à partir du modèle versionné (si le fichier n'existe pas encore) :

```bash
test -f .env || cp .env.example .env
```

Ouvrir `.env` dans un éditeur, renseigner `RAPPORTS_CLE` avec la clé de test communiquée hors du dépôt et choisir le profil souhaité. Les paramètres facultatifs peuvent être laissés non définis plutôt que renseignés avec des valeurs vides.

- `.env` est ignoré par Git; `.env.example` ne contient aucun secret.
- Ne jamais ajouter de clé au code, aux fichiers de ressources, au Dockerfile, à Compose, aux logs, aux captures ou à la documentation.
- Dans GitHub Actions, créer le secret de dépôt `RAPPORTS_CLE` dans **Settings → Secrets and variables → Actions**. Ne pas copier sa valeur dans le workflow.

## 4. Données, export Excel et rapport quotidien

### Persistance

Par défaut, les données sont enregistrées dans `data/tasks.properties`, au format Java Properties en UTF-8. Le chemin peut être changé via la configuration.

- Fichier absent : démarrage avec une liste vide.
- Fichier valide : chargement automatique avant le menu; les nouveaux identifiants restent uniques.
- Fichier illisible ou invalide : message d'erreur et interruption du démarrage sans modification du fichier.
- Échec d'écriture : message d'erreur, sans fausse confirmation de sauvegarde.

La sauvegarde conserve les titres, priorités, échéances, statuts et identifiants. Le format des fichiers historiques est préservé. Les dates sont facultatives; les statuts sont représentés par l'énumération Java `Status`.

Les logs techniques se trouvent dans `logs/taskflow.log`. Les chemins relatifs se résolvent depuis le répertoire de travail, sauf disposition particulière de la configuration.

### Export Excel (option 8)

L'export utilise les tâches actuellement en mémoire et produit un fichier `.xlsx`. Appuyer sur Entrée pour utiliser `tasks.xlsx`, ou saisir un nom de fichier valide. Un chemin relatif est résolu dans le dossier d'exports configuré; un chemin absolu fourni par l'utilisateur est conservé. Le dossier de destination doit exister. Un fichier existant peut être remplacé.

Le classeur contient les colonnes ID, Titre, Priorité, Échéance et Statut, avec en-têtes figés et filtres lorsqu'il contient des tâches. Une échéance absente donne une cellule vide; une liste vide donne un classeur contenant les en-têtes. Saisir `/annuler` pour annuler l'export.

### Rapport quotidien (option 9)

`RapportService.genererResume(List<Task>, LocalDate)` calcule :

- le nombre de tâches à faire;
- le nombre de tâches terminées;
- le nombre de tâches en retard.

Le retard est calculé avec `Task.estEnRetard(LocalDate)`. Une tâche à faire dont l'échéance est antérieure à la date de référence est en retard; une tâche terminée n'est pas comptée comme telle. Les tâches en retard font donc partie du total des tâches à faire.

Le menu génère le résumé à partir de la date du jour, affiche l'URL du service et la clé masquée (quatre premiers caractères suivis de quatre astérisques), confirme l'envoi simulé et revient au menu. Aucun appel HTTP n'est réalisé, aucune tâche n'est modifiée et aucune sauvegarde n'est déclenchée.

## 5. Construction et tests (volet A et B5)

À la racine du dépôt, dans Bash :

```bash
./mvnw -B clean verify
```

JUnit 5 vérifie la logique métier, la gestion des cas limites et invalides, la persistance, les exports, la configuration et le rapport quotidien. Les classes de test sont situées dans `src/test/java/taskflow/`.

| Classe de test | Cas lors de la validation locale B4 | Périmètre |
|---|---:|---|
| `TaskTest` | 16 | États, propriétés et règles métier |
| `TaskManagerTest` | 17 | Gestion des tâches et identifiants |
| `FileManagerTest` | 19 | Sauvegarde, chargement et fichiers invalides |
| `ExcelExporterTest` | 4 | Création et contenu des classeurs |
| `ConfigurationTest` | 12 | Profils, priorité des sources, absence et masquage de clé |
| `RapportServiceTest` | 8 | Comptage, échéances et listes vides |
| `ConsoleUIRapportTest` | 2 | Option 9, retour au menu et confidentialité |
| **Total** | **78** | **0 échec, 0 erreur, 0 test ignoré lors de cette validation** |

La configuration est testée avec des variables et des propriétés fournies en argument à `Configuration.charger(...)`, sans dépendre des réglages réels du poste. Exemple de lancement ciblé :

```bash
./mvnw -B test -Dtest=ConfigurationTest
```

### Couverture JaCoCo

Après `verify`, ouvrir `target/site/jacoco/index.html` dans un navigateur. Le rapport permet de consulter la couverture des lignes par classe et les instructions non couvertes. Le seuil demandé est de 70 % pour le périmètre des classes de logique et de persistance visées par l'énoncé; consulter le rapport issu de la validation finale pour les valeurs obtenues.

Le travail de correction suit la démarche test rouge, puis correction et test vert. Les traces des exécutions sont conservées dans GitHub Actions. Les tests ne doivent pas être désactivés pour faire réussir un build.

### Vérifications fonctionnelles historiques

Après avoir défini `RAPPORTS_CLE` comme indiqué en section 2, lancer à la racine :

```bash
./verification/rejouer.sh
./verification/verifier-export.sh
```

Le premier script construit le JAR, isole les données utilisées pendant les tests et rejoue les huit scénarios historiques 01 à 08. Il adapte temporairement la référence du menu en ajoutant les options Excel et rapport, sans modifier les références historiques. Le second vérifie les destinations, extensions, logs, messages, données conservées et contenus XLSX.

Résultats observés sur la version 1.2.0 : **8 scénarios réussis sur 8, aucun échec, et tous les tests Excel réussis**. Les rapports de validation et le pipeline de la branche principale permettent de retrouver les résultats les plus récents.

## 6. Docker et Docker Compose (volet C)

L'image utilise l'environnement d'exécution officiel `eclipse-temurin:21-jre`. Le Dockerfile copie le Fat JAR préparé sous `target/docker/taskflow.jar`, puis exécute `java -jar /app/taskflow.jar`. Le runtime ne contient pas Maven ni les sources Java du projet. Le fichier `.dockerignore` écarte les fichiers inutiles au build, notamment la configuration locale et les sources Git.

### Construire l'image locale

Depuis la racine du dépôt, avec Docker démarré :

```bash
./mvnw -B clean package
mkdir -p target/docker
cp target/taskflow-1.2.0.jar target/docker/taskflow.jar

docker build -t taskflow:1.2.0 .
docker images taskflow
```

Résultat attendu : une image `taskflow:1.2.0`. Préparer ensuite le fichier `.env` conformément à la section 3.

### Lancer avec un volume et un montage

Toujours à la racine du dépôt :

```bash
mkdir -p exports
docker volume create taskflow-data

# macOS / Linux
exports_hote="$(pwd)/exports"
```

Sous Windows avec Git Bash, utiliser plutôt ces deux dernières lignes de configuration du montage :

```bash
export MSYS_NO_PATHCONV=1
exports_hote="$(pwd -W)/exports"
```

Lancer ensuite le conteneur :

```bash
docker run -it --rm \
  --env-file .env \
  -e TASKFLOW_DONNEES=/app/data/tasks.properties \
  -e TASKFLOW_EXPORTS=/app/exports \
  -v taskflow-data:/app/data \
  -v "$exports_hote:/app/exports" \
  taskflow:1.2.0
```

- `-it` permet l'interaction avec le menu.
- `--rm` supprime le conteneur à sa fermeture, mais conserve le volume nommé `taskflow-data`.
- L'option 3 écrit dans le volume; relancer la même commande puis choisir l'option 4 pour retrouver les données.
- L'option 8 écrit les classeurs dans le dossier `exports/` du poste hôte, ignoré par Git.

### Docker Compose

Le fichier `compose.yaml` définit le service `taskflow`, son image, son fichier d'environnement, les chemins internes, le volume nommé et le montage des exports.

Après avoir construit et préparé le JAR avec les trois premières commandes de la section précédente, vérifier que `.env` est configuré puis lancer :

```bash
mkdir -p exports
docker compose build
docker compose run --rm taskflow
```

Choisir une tâche, sauvegarder avec `3`, quitter avec `0` et relancer le service pour vérifier la persistance. Compose gère son propre volume nommé associé au projet; il ne faut pas supposer que ce volume est celui créé par la commande `docker run` précédente.

Arrêter et nettoyer le projet en conservant les volumes :

```bash
docker compose down
```

**Attention :** `docker compose down -v` supprime également les volumes gérés par Compose et les tâches qu'ils contiennent. Réserver cette commande au nettoyage volontaire d'un environnement de test, après avoir sauvegardé toute donnée utile. Elle ne doit jamais être exécutée pendant un rollback.

## 7. Intégration continue (volet D)

Le workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) s'exécute lors des pull requests vers `main` et des pushs sur `main`.

```mermaid
flowchart LR
    A[Pull request ou push sur main] --> B[build]
    B --> C[Maven verify : JUnit et JaCoCo]
    C --> D[Scénario fonctionnel du Fat JAR]
    D --> E[Artefacts JAR et JaCoCo]
    E --> F{Push sur main ?}
    F -->|Oui| G[publier : image GHCR]
    F -->|Non| H[Fin de la CI]
```

### Job build (D1)

Sur `ubuntu-latest`, le job récupère le dépôt, installe Java 21 (Temurin) avec le cache Maven, puis exécute `./mvnw -B verify` pour compiler, lancer les tests et produire le Fat JAR et le rapport de couverture.

### Validation fonctionnelle du Fat JAR (D2)

Après la construction, le pipeline :

1. Identifie le Fat JAR, sans utiliser le JAR original non assemblé.
2. Crée un dossier temporaire isolé et configure `APP_ENV=test`, les chemins de travail et le secret de dépôt `RAPPORTS_CLE`.
3. Lance le JAR avec le scénario `verification/scenarios/01-liste-vide.txt` (options 4 puis 0).
4. Adapte la référence historique `verification/references/01-liste-vide.txt` avec `awk` en ajoutant provisoirement les options 8 et 9.
5. Compare la sortie à cette référence adaptée avec `diff -u`.

Toute différence provoque l'échec du job. Lorsque la sortie correspond, les logs affichent `Validation fonctionnelle reussie.`.

### Artefacts (D3)

Le pipeline copie le JAR ayant réussi le scénario vers `target/docker/taskflow.jar` et vérifie que la copie est identique. Deux artefacts sont publiés dans GitHub Actions :

| Artefact | Contenu |
|---|---|
| `taskflow-jar` | Fat JAR exécutable déjà testé |
| `rapport-jacoco` | Rapport de couverture HTML et fichiers associés |

Pour consulter les résultats, ouvrir l'onglet Actions, sélectionner une exécution et télécharger l'artefact correspondant. En cas d'échec, ouvrir le job puis l'étape en rouge pour identifier le test ou la comparaison en erreur.

### Protection de main

Le ruleset actif impose une pull request, une approbation par un autre collaborateur disposant des droits d'écriture, le succès du check obligatoire `build` et une branche à jour. Le propriétaire ne doit pas contourner ces contrôles. Aucun push direct sur `main` après la mise en place de la protection.

## 8. Livraison continue et retour arrière (volet E)

Le job `publier` dépend du job `build` et ne s'exécute que sur un push dans `main`, après un build réussi. Il est volontairement ignoré sur les pull requests.

Il télécharge l'artefact `taskflow-jar`, construit l'image à partir de ce même JAR, sans nouvelle compilation, puis publie sur GHCR avec le jeton GitHub Actions et la permission `packages: write`.

**Registre public :** [ghcr.io/andrebiongele/taskflow](https://github.com/andrebiongele/TaskFlow-Groupe22/pkgs/container/taskflow)

Chaque publication reçoit une étiquette `run-N-A` contenant le numéro de l'exécution et celui de sa tentative. Les images portent également la référence du dépôt et du commit dans leurs labels OCI. Elles sont construites pour Linux AMD64 et ARM64.

### Versions dont la publication et le retour arrière ont été vérifiés

| Étiquette GHCR | Révision | Validation |
|---|---|---|
| `run-38-1` | `d33c289` | [CI #38](https://github.com/andrebiongele/TaskFlow-Groupe22/actions/runs/50574577161) : première publication, téléchargement public |
| `run-40-1` | `b9386e3` | [CI #40](https://github.com/andrebiongele/TaskFlow-Groupe22/actions/runs/50576343735) : version Maven 1.2.0, deuxième publication |

D'autres images peuvent être produites après la mise à jour de la documentation. Pour installer exactement la version remise, utiliser l'étiquette GHCR indiquée dans Moodle, associée à la révision du tag Git `v1.2.0`. Les deux étiquettes ci-dessus restent les références du test de rollback réalisé le 19 décembre 2026.

### Installer sans Java ni Maven

Sur un poste disposant de Docker, dans Bash, en dehors du dépôt Git :

```bash
mkdir -p "$HOME/taskflow-installation"
cd "$HOME/taskflow-installation"
mkdir -p exports

docker pull ghcr.io/andrebiongele/taskflow:run-40-1
docker volume create taskflow-installation-data
```

Créer un fichier local `.env` (ne pas écraser un fichier existant contenant des réglages utiles) :

```bash
test -f .env || cat > .env <<'CONFIG'
APP_ENV=test
RAPPORTS_CLE=
TASKFLOW_DONNEES=/app/data/tasks.properties
TASKFLOW_EXPORTS=/app/exports
CONFIG
```

Renseigner la clé de test dans ce fichier avec un éditeur de texte. Ne jamais le partager ni le versionner.

Définir le chemin du dossier d'exports en fonction du système :

```bash
# macOS / Linux
exports_hote="$(pwd)/exports"
```

```bash
# Windows / Git Bash, à la place
export MSYS_NO_PATHCONV=1
exports_hote="$(pwd -W)/exports"
```

Lancer l'image publiée :

```bash
docker run -it --rm \
  --env-file .env \
  -v taskflow-installation-data:/app/data \
  -v "$exports_hote:/app/exports" \
  ghcr.io/andrebiongele/taskflow:run-40-1
```

Résultat attendu : le menu TaskFlow s'affiche, sans compilation et sans clonage du code source.

### Revenir à la version précédente (rollback)

Dans la nouvelle version, créer une tâche, choisir `3` pour la sauvegarder, vérifier son contenu avec `4` puis quitter avec `0`.

Depuis le même dossier et dans le même terminal :

```bash
docker pull ghcr.io/andrebiongele/taskflow:run-38-1

docker run -it --rm \
  --env-file .env \
  -v taskflow-installation-data:/app/data \
  -v "$exports_hote:/app/exports" \
  ghcr.io/andrebiongele/taskflow:run-38-1
```

Choisir `4` : les tâches sauvegardées précédemment doivent être présentes. Ne supprimer ni le volume, ni le fichier de configuration. Les tâches appartiennent au volume, pas au conteneur.

**Test réel du 19 décembre 2026 :** la tâche fictive « observation de retour en arriere » (ID 1, priorité NORMALE, statut A_FAIRE, aucune échéance), sauvegardée sous `run-40-1`, a été retrouvée avec les mêmes informations sous `run-38-1`. Les deux images avaient été téléchargées depuis le registre public. Le test a été effectué sur macOS, dans un dossier distinct du dépôt, avec un volume conservé.

## 9. Architecture et organisation du dépôt

```text
TaskFlow-Groupe22/
├── .github/workflows/ci.yml          # CI et livraison
├── .mvn/                            # Maven Wrapper
├── docs/                           # documentation MP1 à MP3
├── src/
│   ├── main/
│   │   ├── java/taskflow/           # code Java
│   │   └── resources/               # profils et logback.xml
│   └── test/java/taskflow/           # tests JUnit
├── verification/
│   ├── scenarios/                   # entrées des scénarios
│   ├── references/                  # sorties historiques attendues
│   ├── donnees/                     # données fictives de test
│   ├── rejouer.sh
│   ├── verifier-export.sh
│   └── vérificationFATJAR.bat
├── .dockerignore
├── .env.example
├── .gitignore
├── compose.yaml
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

| Classe principale | Responsabilité |
|---|---|
| `Main` | Charge la configuration, initialise les services, recharge les données puis démarre la console |
| `ConsoleUI` | Menu, saisies et orchestration des opérations |
| `Task`, `Priorite`, `Status` | Modèle métier et règles relatives aux tâches |
| `TaskManager` | Gestion des tâches en mémoire et de leurs identifiants |
| `FileManager` | Sauvegarde et chargement des tâches |
| `ExcelExporter` | Génération des classeurs XLSX |
| `Configuration` | Choix du profil, résolution des paramètres, validation et masquage de la clé |
| `RapportService` | Calcul du résumé quotidien indépendant de la console et du réseau |

Les répertoires générés localement, notamment `target/`, `logs/` et `exports/`, ne sont pas des sources à versionner. Les données réelles et les secrets doivent rester hors des commits; les fichiers de test historiques sont conservés.

## 10. Équipe et contribution

| Membre | Principales contributions MP3 |
|---|---|
| ANDRE MATAKA BIONGELE | Coordination, tests et correction rouge/vert (A), Docker Compose (C2), artefacts (D3), publication et retour arrière (E) |
| ESSONINAM YVETTE ALOEYI | Configuration et intégration au démarrage et aux exports (B1, B2) |
| DABIE MAGBI ARMEL LAURENS | Dockerfile et construction de l'image (C1) |
| MARC-ANDRE CHAUMONT | Service et menu du rapport quotidien (B3, B4), validation fonctionnelle CI (D2) |
| MAMADOU BHOYE BARRY | Tests de configuration (B5), structure du pipeline CI (D1) |

Cette synthèse des contributions techniques est à lire avec l'historique des commits, des PR et la documentation de l'organisation de l'équipe.

Processus de contribution :

1. Créer ou sélectionner une Issue avec des critères d'acceptation.
2. Partir de `main` à jour et créer une branche dédiée.
3. Implémenter, tester, documenter et effectuer des commits ciblés.
4. Publier la branche et ouvrir une pull request vers `main`.
5. Obtenir la revue requise, corriger les problèmes et attendre un check `build` vert.
6. Fusionner lorsque toutes les règles sont respectées; vérifier ensuite le pipeline de `main`.

Documentation complémentaire conservée dans le dépôt :

- [Architecture](docs/architecture.md)
- [Construction et dépendances](docs/build.md)
- [Refactorings](docs/refactoring.md)
- [Vérification](docs/verification.md)
- [Organisation de l'équipe](docs/organisation.md)

## 11. Livraison du mini-projet 3

La remise correspond à la version Maven **1.2.0** et à l'étiquette Git annotée `v1.2.0` placée sur le commit remis. Les tags historiques, notamment `v1.1.0`, restent disponibles.

Le dépôt doit contenir le document Word final dans `docs/Documentation_TaskFlow.docx`. Le dernier pipeline sur `main` doit être vert et l'image correspondant au commit remis doit être accessible publiquement sur GHCR. L'enseignant doit être ajouté comme collaborateur selon le compte indiqué dans Moodle.

Une fois le tag final créé et poussé, produire l'archive depuis la racine du dépôt :

```bash
git archive --format=zip -o TaskFlow_MP3_Equipe22.zip v1.2.0
```

La remise Moodle comprend l'URL du dépôt, le tag et l'identifiant du commit remis, l'URL du paquet GHCR et l'étiquette exacte de l'image correspondante, la clé de test communiquée uniquement dans le texte de la remise et l'archive ZIP. Aucun secret ni fichier local de configuration ne doit figurer dans l'archive.
