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
