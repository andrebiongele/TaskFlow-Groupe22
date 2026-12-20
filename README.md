# TaskFlow Groupe 22

Par:**ANDRE MATAKA BIONGELE**,
	 **ESSONINAM YVETTE ALOEYI**,
	 **DABIE MAGBI ARMEL LAURENS**,
	 **MARC-ANDRE CHAUMONT**,
	 **MAMADOU BHOYE BARRY**

Pour: Prof. **ELOUASBI SAMIR**

**INF1763 : Techniques et outils professionnels de développement logiciel**  
**Mini-projet 1 : organisation agile et développement collaboratif**  
**Automne 2026, Université du Québec en Outaouais **


## 1. Présentation

TaskFlow est une application **Java en ligne de commande** destinée à gérer des tâches de travail. Chaque tâche possède un identifiant unique, un titre, une priorité (`BASSE`, `NORMALE`, `ELEVEE`), une échéance facultative et un statut (`A_FAIRE`, `TERMINEE`).

L'application permet de créer et modifier des tâches en mémoire, de les **sauvegarder explicitement** dans un fichier local, puis de retrouver les données enregistrées au prochain démarrage.

**Équipe : Groupe 22**

| Membre | Nom | Responsabilités principales |
|---|---|---|
| A | ANDRE MATAKA BIONGELE | Coordination, US01, US10, US11, US13, intégration console |
| B | MAMADOU BHOYE BARRY | US02, US04, US05 |
| C | DABIE MAGBI ARMEL LAURENS | US03, US09, US12, US14 |
| D | ESSONINAM YVETTE ALOEYI | US06, US07, US08 |
| E | MARC-ANDRE CHAUMONT |intégration console|

Dépôt : <https://github.com/andrebiongele/TaskFlow-Groupe22>  
Suivi des récits et des PR : [Issues](https://github.com/andrebiongele/TaskFlow-Groupe22/issues) · [Pull requests](https://github.com/andrebiongele/TaskFlow-Groupe22/pulls)  
Tableau GitHub Projects : **[https://github.com/users/andrebiongele/projects/1/views/1]**

## 2. Fonctionnalités

Le menu prévu dans la version intégrée est :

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

- **Ajout (US01)** : titre obligatoire; priorité `NORMALE` par défaut; échéance facultative; identifiant automatiquement attribué.
- **Consultation (US02)** : identifiant, titre, priorité, échéance et statut de chaque tâche; message si la liste est vide.
- **Terminaison (US04)** : passage à `TERMINEE`, avec signalement des identifiants inconnus et tâches déjà terminées.
- **Priorité (US05)** : modification entre `BASSE`, `NORMALE` et `ELEVEE`.
- **Échéances (US06, US07, US08)** : ajout, remplacement ou retrait; dates saisies au format `AAAA-MM-JJ`.
- **Sauvegarde (US09, US14)** : commande explicite d'écriture, avec message d'erreur en cas d'échec.
- **Rechargement (US03, US11, US12, US13)** : lecture automatique au démarrage; liste vide si le fichier manque; arrêt du démarrage si le fichier est illisible ou invalide; identifiants uniques après rechargement.
- **Sortie (US10)** : l'option `0` ferme normalement l'application.

> **État de la livraison :** la liste ci-dessus décrit la version d'intégration prévue. Avant la remise, confirmer que chaque fonctionnalité est présente et testée **dans le commit final de `main`**. Les fonctionnalités non fusionnées doivent être indiquées comme telles dans les Issues et dans `docs/verification.md`.

## Installation et exécution

### Prérequis

- Java 21 ou une version compatible.
- Git, uniquement pour récupérer les sources et construire le projet.

### Exécution à partir de la version distribuée

Télécharger le fichier taskflow-1.1.0.jar depuis la section Releases du dépôt GitHub.

Ouvrir un terminal dans le dossier contenant le fichier, puis exécuter :

```bash
java -jar taskflow-1.1.0.jar
```

Aucune installation de Maven ou de bibliothèque externe n'est nécessaire pour utiliser cette version.

### Construction depuis les sources

```bash
git clone https://github.com/andrebiongele/TaskFlow-Groupe22.git
cd TaskFlow-Groupe22
./mvnw clean package
java -jar target/taskflow-1.2.0-SNAPSHOT.jar
```

Sous Windows :

```powershell
.\mvnw.cmd clean package
java -jar target/taskflow-1.2.0-SNAPSHOT.jar
```

### Vérifications automatisées

Sous macOS, Linux ou un environnement Bash compatible :

```bash
./verification/rejouer.sh
./verification/verifier-export.sh
```

### Fichiers générés

| Fichier | Rôle |
|---|---|
| data/tasks.properties | Persistance des tâches |
| logs/taskflow.log | Journalisation technique |
| tasks.xlsx | Export Excel par défaut |

Ces fichiers sont créés relativement au répertoire de travail de l'application.

## Vérification de non-régression

Sous macOS, Linux ou un environnement Bash compatible :

```bash
./verification/rejouer.sh
```

Le script construit l'application et rejoue les huit scénarios historiques du mini-projet 1.

## Intégration continue (D1)

Chaque pull request vers `main` et chaque push sur `main` déclenchent le workflow GitHub Actions [`.github/workflows/ci.yml`](.github/workflows/ci.yml). Le job `build` s'exécute sur `ubuntu-latest` :

| Step | Rôle |
|---|---|
| Récupérer le code | `actions/checkout@v7.0.1` |
| Installer Java 21 avec cache Maven | `actions/setup-java@v6.3.0` (Temurin, `cache: maven`) |
| Construire et tester | `./mvnw -B verify` : compilation, tests JUnit, rapport JaCoCo, Fat JAR |
| Valider le scénario fonctionnel | Exécution du Fat JAR sur un scénario et comparaison `diff -u` (voir D2) |

- Un test ou un scénario en échec rend le job `build` rouge : la pull request ne doit pas être fusionnée.
- Aucun test n'est ignoré (`-DskipTests` et `@Disabled` sont interdits).
- La clé `RAPPORTS_CLE` est fournie par un secret du dépôt (Settings > Secrets and variables > Actions). Sa valeur n'apparaît jamais dans le dépôt ni dans les logs.

Pour reproduire la vérification du pipeline en local, à la racine du dépôt, dans Git Bash :

```bash
./mvnw -B clean verify
```

Résultat attendu : `Tests run: …, Failures: 0, Errors: 0` puis `BUILD SUCCESS`.

## Tests de configuration (B5)

[`ConfigurationTest`](src/test/java/taskflow/ConfigurationTest.java) vérifie `Configuration.charger(...)` sans lire ni modifier les variables système réelles : chaque test fournit ses propres valeurs, et la clé de test est générée en mémoire (`UUID`).

| Cas vérifié | Résultat attendu |
|---|---|
| `APP_ENV` absent | Profil `dev` |
| Profils `dev`, `test`, `prod` | URL du fichier du profil, chemins communs de `application.properties` |
| Variable d'environnement définie | Elle l'emporte sur les fichiers |
| Paramètre Java `-D` défini | Il l'emporte sur la variable d'environnement |
| `RAPPORTS_CLE` absente, vide ou trop courte | Refus avec un message qui nomme `RAPPORTS_CLE`, sans afficher la valeur |
| `-Drapports.cle` vide | Refus, sans revenir à la variable d'environnement |
| `APP_ENV` inconnu | Refus avec un message qui nomme `APP_ENV` |
| Masquage | Quatre premiers caractères suivis de `****` |

Pour lancer uniquement ces tests :

```bash
./mvnw clean test -Dtest=ConfigurationTest
```

Résultat attendu : `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`.

## Persistance

Les tâches sont sauvegardées dans `data/tasks.properties`, relativement au répertoire de travail de l'application.

## Documentation

- [Refactorings](docs/refactoring.md)
- [Construction et dépendances](docs/build.md)
- [Vérification](docs/verification.md)
- [Organisation de l'équipe](docs/organisation.md)

## 4. Récupérer, compiler et lancer

Depuis un terminal :

```bash
git clone https://github.com/andrebiongele/TaskFlow-Groupe22.git
cd TaskFlow-Groupe22
javac -encoding UTF-8 -d out src/taskflow/*.java
java -cp out taskflow.Main
```

Si le dépôt est privé, il faut disposer des droits GitHub nécessaires avant le clonage.

**Important :** exécuter les commandes depuis la **racine du dépôt**, car le chemin relatif des données est `data/tasks.properties`.

Après une modification du code, recompiler avec `javac` avant de relancer `Main`.

## 5. Exemple d'utilisation

1. Démarrer l'application. Lors de la première utilisation, aucune tâche n'est chargée si le fichier est absent.
2. Choisir `1`, entrer `Vérifier la sauvegarde du serveur`, priorité `ELEVEE` et échéance `2026-11-05`.
3. Choisir `1` de nouveau, entrer `Mettre à jour le guide utilisateur`, laisser la priorité par défaut et l'échéance vide.
4. Choisir `4` pour afficher les deux tâches.
5. Choisir `6` pour modifier la priorité de la deuxième tâche.
6. Choisir `5` pour terminer la première tâche.
7. Choisir `3` pour **sauvegarder explicitement**.
8. Choisir `0` pour quitter, puis relancer `java -cp out taskflow.Main`.
9. Choisir `4` : les informations sauvegardées doivent être retrouvées avec les mêmes identifiants.
10. Choisir `1` pour ajouter une nouvelle tâche : son identifiant ne doit pas entrer en conflit avec ceux rechargés.

Lors d'une saisie interactive, `/annuler` permet de revenir au menu dans les écrans où cette commande est proposée.

## 6. Sauvegarde et fichier de données

**Emplacement :** `data/tasks.properties` (relatif à la racine du projet).  
**Format :** Java `Properties`, enregistré et lu en **UTF-8**.

Exemple *illustratif* du contenu logique :

```properties
task.count=2
task.1.id=1
task.1.titre=Verifier la sauvegarde du serveur
task.1.priorite=ELEVEE
task.1.echeance=2026-11-05
task.1.statut=TERMINEE
task.2.id=2
task.2.titre=Mettre a jour le guide utilisateur
task.2.priorite=NORMALE
task.2.echeance=
task.2.statut=A_FAIRE
```

Les indices vont de `1` à `task.count`. Une échéance absente correspond à une valeur vide. Les valeurs internes du statut utilisent la classe Java **`Status`** et la méthode **`getStatus()`** (convention retenue par l'équipe).

**Règle essentielle :** créer/modifier une tâche n'écrit pas immédiatement sur disque. **Seule l'option 3 effectue une sauvegarde.** Les changements non sauvegardés sont perdus lorsque l'application se ferme. Au lancement suivant, seul le contenu de la dernière sauvegarde est restauré.

- Fichier absent : démarrage avec une liste vide.
- Fichier présent et valide : chargement automatique avant le menu.
- Fichier illisible ou mal formé : affichage d'une erreur puis interruption du démarrage, sans modifier le fichier.
- Sauvegarde impossible : message d'échec, pas de confirmation de réussite.

Pour rejouer les scénarios de première utilisation, **déplacer ou sauvegarder une copie** de `data/tasks.properties` avant de le retirer temporairement. Ne pas détruire une sauvegarde utile.

## 7. Exportation Excel

TaskFlow permet d'exporter toutes les tâches présentes en mémoire vers un fichier Excel.

1. Sélectionner l'option 8 du menu.
2. Indiquer le chemin d'un fichier portant l'extension .xlsx.
3. Appuyer sur Entrée sans saisir de chemin pour utiliser tasks.xlsx.
4. Saisir /annuler pour annuler l'opération.

Le classeur contient les colonnes ID, Titre, Priorité, Échéance et Statut.
Les en-têtes restent visibles lorsqu'on fait défiler la feuille. Lorsque des tâches sont présentes, on peut les filtrer directement dans Excel. Une tâche sans échéance laisse la cellule vide. Si la liste est vide, seuls les en-têtes sont exportés.

Le dossier de destination doit exister. Si le fichier existe déjà, il peut être remplacé.

Les erreurs techniques sont enregistrées dans logs/taskflow.log.

L'exportation est indépendante de la sauvegarde des tâches.

## Rapport quotidien (B3 et B4)

La version 1.2.0 de TaskFlow introduit une fonctionnalité de génération de rapports quotidiens permettant aux utilisateurs de consulter l'état d'avancement de leurs tâches.

Cette fonctionnalité comprend deux composantes : le service de génération du rapport (B3) et son intégration au menu principal (B4).

### Génération du rapport quotidien (B3)

La classe `RapportService` permet de produire un résumé quotidien à partir de la liste actuelle des tâches et d'une date de référence.

Elle utilise la méthode suivante :

```java
public String genererResume(
    List<Task> taches,
    LocalDate dateReference
);
```

Le rapport présente les statistiques suivantes :

- Le nombre de tâches à faire (`A_FAIRE`).
- Le nombre de tâches terminées (`TERMINEE`).
- Le nombre de tâches en retard.

La détection des retards repose sur la méthode existante `Task.estEnRetard(LocalDate)`, ce qui permet de réutiliser les règles métier déjà présentes dans l'application.

Le service prend également en charge les listes de tâches vides.

Il ne réalise aucun appel réseau et ne dépend pas directement de la configuration.

### Intégration au menu principal (B4)

La génération du rapport quotidien est accessible à partir de l'option 9 du menu principal :

```text
9. Générer le rapport quotidien
```

Lorsque cette option est sélectionnée, TaskFlow :

1. Récupère la liste actuelle des tâches.
2. Génère le résumé à partir de la date du jour.
3. Affiche le nombre de tâches à faire, terminées et en retard.
4. Affiche l'URL configurée du service de rapports.
5. Affiche la clé de configuration sous une forme masquée.
6. Confirme la simulation de l'envoi du rapport.
7. Retourne au menu principal.

L'envoi du rapport est simulé localement, sans effectuer de requête HTTP.

Cette opération ne modifie pas les tâches et ne déclenche aucune sauvegarde.

### Sécurité et configuration

Les paramètres du service de rapports sont obtenus à partir de la classe `Configuration`.

La clé de configuration n'est jamais affichée intégralement. Seuls ses quatre premiers caractères sont présentés, suivis de quatre astérisques.

Exemple fictif :

```text
Clé masquée : TEST****
```

La valeur complète de la clé ne doit jamais être inscrite dans le dépôt, les journaux ou les captures de validation.

### Tests et validation

Les fonctionnalités B3 et B4 sont vérifiées à l'aide de tests unitaires JUnit 5.

Les tests couvrent notamment :

- La génération d'un rapport avec une liste vide.
- Le comptage des tâches à faire et terminées.
- La détection des tâches en retard.
- Les échéances passées, présentes et futures.
- Le traitement des tâches terminées.
- L'affichage du rapport depuis le menu.
- Le masquage de la clé.
- Le retour au menu principal.

Les classes de test sont :

```text
src/test/java/taskflow/RapportServiceTest.java
src/test/java/taskflow/ConsoleUIRapportTest.java
```

La commande de validation est :

```bash
./mvnw clean verify
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd clean verify
```

Lors de la validation locale des fonctionnalités B3 et B4, les résultats suivants ont été obtenus :

```text
Tests run: 78
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Ces résultats correspondent à une validation locale. La suite complète doit être exécutée de nouveau sur la version finale du projet.

---

## Validation fonctionnelle dans GitHub Actions (D2)

Le pipeline d'intégration continue de TaskFlow comprend une étape de validation fonctionnelle permettant de vérifier le fonctionnement du fichier JAR exécutable.

Cette étape est définie dans le fichier :

```text
.github/workflows/ci.yml
```

### Fonctionnement de la validation

Après la compilation et l'exécution des tests avec Maven, le pipeline effectue les opérations suivantes :

1. Identifie le Fat JAR généré par Maven.
2. Exclut le fichier `original-taskflow-*.jar`.
3. Crée un répertoire temporaire isolé.
4. Configure le profil d'exécution `test`.
5. Injecte le secret `RAPPORTS_CLE` depuis GitHub Actions.
6. Exécute le scénario fonctionnel `01-liste-vide.txt`.
7. Capture la sortie de l'application.
8. Compare les résultats avec la référence attendue.
9. Fait échouer le pipeline si une différence est détectée.

### Scénario fonctionnel

Le scénario utilisé est :

```text
verification/scenarios/01-liste-vide.txt
```

Il contient les commandes suivantes :

```text
4
0
```

Ce scénario permet de vérifier l'affichage d'une liste de tâches vide ainsi que la fermeture normale de l'application.

La référence historique correspondante est conservée dans :

```text
verification/references/01-liste-vide.txt
```

### Adaptation de la référence historique

Afin de préserver la compatibilité avec les scénarios des mini-projets précédents, la référence historique demeure inchangée.

Le pipeline utilise la commande `awk` pour adapter temporairement la référence en ajoutant les options 8 et 9 du menu.

La référence adaptée est enregistrée dans un fichier temporaire :

```text
reference-mp3.txt
```

Cette approche permet de conserver les fichiers historiques tout en vérifiant le menu de la version 1.2.0.

### Comparaison des résultats

La validation utilise la commande suivante :

```bash
diff -u \
  "$dossier/reference-mp3.txt" \
  "$dossier/sortie.txt"
```

Cette commande compare la sortie réelle du Fat JAR avec la référence adaptée.

Si une différence est détectée, l'étape échoue et le pipeline signale une erreur.

### Sécurité

Le pipeline utilise le profil :

```text
APP_ENV=test
```

La clé du service de rapports est fournie à l'aide du secret GitHub Actions :

```text
RAPPORTS_CLE
```

La valeur du secret n'est jamais inscrite directement dans le fichier `ci.yml`.

Les données utilisées pendant le scénario sont placées dans un répertoire temporaire afin de ne pas modifier les fichiers de données du dépôt.

### Résultat attendu

La validation est considérée comme réussie lorsque :

- Le projet compile correctement.
- Les tests unitaires réussissent.
- Le Fat JAR est exécuté.
- Le scénario fonctionnel se termine normalement.
- La comparaison avec `diff -u` ne révèle aucune différence.

Le pipeline affiche alors :

```text
Validation fonctionnelle reussie.
```

La preuve finale de validation doit être une capture réelle d'une exécution réussie dans GitHub Actions.

## 8. Organisation du projet

```text
TaskFlow-Groupe22/
├── src/
│   └── taskflow/
│       ├── Main.java
│       ├── Task.java
│       ├── TaskManager.java
│       ├── ConsoleUI.java
│       ├── FileManager.java
│       ├── Priorite.java
│       └── Status.java
├── data/
│   └── tasks.properties          # après une sauvegarde
├── 
│   organisation.md
│   architecture.md
│   verification.md
└── README.md
```

Le dossier `out/` est produit localement lors de la compilation et n'est pas un fichier source.

## 9. Vérifications et collaboration

- Procédure de vérification manuelle : [`docs/verification.md`](docs/verification.md).
- Organisation agile, répartition, itérations et décisions : [`docs/organisation.md`](docs/organisation.md).
- Architecture, responsabilités et persistance : [`docs/architecture.md`](docs/architecture.md).
- Gestion du travail : Issues, branches de fonctionnalité, pull requests et revue par un autre membre avant fusion dans `main`.
- Depuis le MP3, une pull request n'est fusionnée que si le job `build` du pipeline CI est vert (voir [Intégration continue](#intégration-continue-d1)).

## 10. Remise

La remise comprend l'URL GitHub, le **hash du commit final** et l'archive `TaskFlow_MP1_Equipe22.zip`. L'archive et le dépôt doivent correspondre au même état du code. Ajouter les données **fictives** nécessaires à la démonstration; ne pas inclure de secrets ou de données personnelles.
