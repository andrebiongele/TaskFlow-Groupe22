# Refactoring — Mini-projet 2

## 1. Filet de sécurité avant refactoring

La référence historique est le tag annoté [`v1.0.0`](https://github.com/andrebiongele/TaskFlow-Groupe22/tree/v1.0.0), commit `2afcd22f5c57b7528850f32821b61da6afdd8fbe`, utilisé comme référence du MP1. La préparation du filet de sécurité a été intégrée par la PR [#29](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/29) sur la branche `test/filet-securite`. La correspondance avec le commit réellement remis sur Moodle n'est pas vérifiée dans ce document.

```text
verification/
├── scenarios/    # 8 fichiers de saisies utilisateur
├── references/   # sorties console historiques de v1.0.0
├── donnees/      # tasks-v1.0.0.properties
└── rejouer.sh    # construction, exécution, comparaison
```

Chaque scénario démarre dans un environnement temporaire indépendant, sans fichier `data/tasks.properties`, sauf le scénario 07 qui recharge une copie du fichier historique créé lors du scénario 06. Les saisies sont redirigées avec `<` et les sorties standard et d'erreur avec `> sortie.txt 2>&1`. Le script compare les sorties avec `diff -u` et retourne un code non nul en cas d'échec.

**Historique :** initialement, le script compilait les sources Java directement. Le 25 novembre 2026, le filet de sécurité a donné 8 réussites et 0 échec sur la version de référence. Après la migration Maven, il construit le projet avec `./mvnw clean package` et exécute le Fat JAR `target/taskflow-1.1.0.jar`.

**Évolution volontaire :** l'ajout de l'option 8 (export Excel) change le menu. Le script adapte temporairement les sorties attendues en insérant cette seule ligne ; les fichiers historiques restent inchangés. Les autres différences sont traitées comme des régressions. Le script de rejeu contrôle les sorties console ; le script complémentaire `verification/verifier-export.sh` contrôle notamment la conservation du fichier de données pendant l'export.

```bash
./verification/rejouer.sh
./verification/verifier-export.sh
```

La vérification du 4 décembre 2026, sur le commit `84bc758d9d085f1763eb21be5c32cf6b755a7b23`, a donné **8 scénarios réussis, 0 échec et tous les tests Excel réussis**. Les traces disponibles des étapes intermédiaires sont indiquées ci-dessous ; un résultat final ne remplace pas la preuve d'un rejeu après chaque petit pas.

## 2. Tableau du diagnostic

Tous les emplacements se rapportent aux sources historiques `src/taskflow/` du tag `v1.0.0`. Six odeurs, cinq types distincts, et les quatre techniques imposées sont représentés.

| ID | Odeur | Fichier, méthode et lignes | Conséquence | Technique | PR |
|---|---|---|---|---|---|
| R1 | Long Method | ConsoleUI.java, demanderInformationsTache(), 77–134 | Saisie, validation et création mêlées | Extract Method | [#38](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/38) |
| R2 | Duplicated Code | ConsoleUI.java, demanderInformationsTache() et demanderModificationPriorite(), 102–103 et 260–261 | Conversion de priorité susceptible de diverger | Extract Method | [#37](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/37) |
| R3 | Magic Numbers | ConsoleUI.java, demarrer() 34–47 et afficherMenu() 51–64 | Numéro du menu et action susceptibles de diverger | Extract Constant | [#39](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/39) |
| R4 | Mysterious Name | TaskManager.java, chargerTaches(), 138 et 148 | Confusion sur le prochain identifiant libre | Rename | [#36](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/36) |
| R5 | Low Cohesion / classe trop chargée | FileManager.java, sauvegarder() 29–70, charger() 74–134, champObligatoire() 136–142 | Conversion et stockage physique couplés | Extract Class | [#44](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/44), [#45](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/45) |
| R6 | Magic Values | FileManager.java, sauvegarder() 33–44, charger() 91–113 | Clés et structure du format répétées | Extract Constant | [#43](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/43) |

Les références R1–R6 renvoient aux PR intégrées ci-dessus ; les Issues associées peuvent être retrouvées dans [le suivi GitHub](https://github.com/andrebiongele/TaskFlow-Groupe22/issues). Les numéros d'Issues individuels ne sont pas attestés dans les traces utilisées.

## 3. Détail des transformations

### R1 — Simplification de la méthode de création de tâche

**Pull request intégrée :** [#38](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/38).

#### Diagnostic

- **Responsable :** Andre Biongele
- **Mauvaise odeur :** Long Method
- **Classe :** `ConsoleUI.java`
- **Méthode :** `demanderInformationsTache()`
- **Emplacement dans v1.0.0 :** lignes 77–134.
- **Technique appliquée :** Extract Method
- **Branche :** `refactor/r1-extraire-methodes-ajout`

#### Problème identifié

La méthode demanderInformationsTache() regroupait plusieurs opérations : lecture des saisies, validation, conversion de l'échéance, création de la tâche, affichage de la confirmation et gestion des exceptions.

Cette concentration de responsabilités rendait la méthode plus difficile à lire et à maintenir.

#### Première transformation — Conversion de l'échéance

Avant :

```java
LocalDate echeance = null;
try {
    if (!saisieDate.isEmpty()) {
        echeance = LocalDate.parse(saisieDate);
    }
} catch (DateTimeParseException e) {
    afficherMessage("Erreur : date invalide.");
    continue;
}
```

Après :

```java
private LocalDate convertirEcheanceFacultative(String saisie) {
    if (saisie.isEmpty()) {
        return null;
    }

    return LocalDate.parse(saisie);
}
```

La méthode appelante utilise désormais cette méthode tout en conservant la gestion des exceptions.

#### Deuxième transformation — Création et confirmation

Avant :

```java
Task tache = taskManager.ajouterTache(titre, priorite, echeance);
afficherMessage("Tâche créée avec succès ! Identifiant : "
    + tache.getId());
```

Après :

```java
private void creerTacheEtConfirmer(
        String titre,
        Priorite priorite,
        LocalDate echeance) {

    Task tache = taskManager.ajouterTache(titre, priorite, echeance);

    afficherMessage("Tâche créée avec succès ! Identifiant : "
        + tache.getId());
}
```

La méthode principale délègue désormais la création et la confirmation à cette méthode spécialisée.

#### Bénéfices

- Réduction de la complexité de la méthode principale.
- Amélioration de la lisibilité.
- Meilleure séparation des opérations.
- Utilisation de méthodes aux responsabilités explicites.
- Conservation du flux de contrôle initial.

#### Vérifications de non-régression

Le refactoring a été réalisé progressivement, avec une exécution du filet de sécurité après chaque transformation.

| Commit | Transformation | Réussites | Échecs |
|---|---|---:|---:|
| f0d4e71 | Extraction de la conversion de l'échéance | 8 | 0 |
| 1f52959 | Extraction de la création et de la confirmation | 8 | 0 |

Les sorties de référence sont restées inchangées selon les comparaisons effectuées par le script.

#### Impact fonctionnel

Aucun changement de comportement observé dans les scénarios de référence.

L'ordre des saisies, les messages, les annulations, les exceptions et les instructions de contrôle sont conservés.

### R2 — Centralisation de la conversion des priorités

**Pull request intégrée :** [#37](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/37).

#### Diagnostic

- **Responsable :** Andre Biongele
- **Type de mauvaise odeur :** Duplicated Code
- **Classe :** `ConsoleUI.java`
- **Emplacement dans v1.0.0 :** lignes 102–103 et 260–261.
- **Technique appliquée :** Extract Method.
- **Branche :** `refactor/r2-conversion-priorite`

#### Problème identifié

La logique de conversion des chaînes de caractères en valeurs de l'énumération Priorite était dupliquée dans les méthodes `demanderInformationsTache()` et demanderModificationPriorite(). Cette duplication augmentait le risque d'incohérence lors de modifications futures.

#### Avant le refactoring

Les deux méthodes effectuaient indépendamment la conversion suivante :

```java
Priorite.valueOf(saisiePriorite
    .toUpperCase(Locale.ROOT)
    .replace('É', 'E'));
```

#### Après le refactoring

La logique commune est désormais centralisée dans une méthode privée :

```java
private Priorite convertirPriorite(String saisie) {
    return Priorite.valueOf(
        saisie.toUpperCase(Locale.ROOT)
              .replace('É', 'E')
    );
}
```

Les deux méthodes concernées appellent désormais convertirPriorite().

#### Bénéfices

- Suppression de la duplication.
- Respect du principe DRY.
- Amélioration de la maintenabilité.
- Centralisation de la règle de conversion.
- Conservation des règles de validation propres à chaque fonctionnalité.

#### Vérifications de non-régression

Le script `./verification/rejouer.sh` a été exécuté après les modifications.

- Scénarios réussis : 8.
- Scénarios échoués : 0.
- Nombre d'occurrences de Priorite.valueOf() dans ConsoleUI : 1.
- Nombre d'appels à convertirPriorite() : 2.

#### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence. La priorité par défaut, les messages d'erreur et les mécanismes d'annulation sont conservés.

### R3 — Remplacer les nombres magiques du menu

**Pull request intégrée :** [#39](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/39).

#### Diagnostic

- **Contribution :** Yvette ALOEYI (commit `4d782c4`).
- **Branche :** `refactor/r3-constantes-menu`.

- **Mauvaise odeur** — Nombres magiques.
- **Emplacement dans `v1.0.0`** — `src/taskflow/ConsoleUI.java`, dans `demarrer()` (lignes 34–47) et `afficherMenu()` (lignes 51–64).
- **Technique appliquée** — Extraction de constantes (*Extract Constant*).

Les numéros du menu étaient écrits deux fois, dans le `switch` qui lance les actions et dans le texte affiché. Si on changeait un numéro à un seul endroit, le choix affiché pouvait ne plus correspondre à la bonne action.

#### Avant et après le refactoring

**Avant**, le numéro `1` était écrit directement dans les deux méthodes.

```java
// Dans demarrer()
case 1 -> demanderInformationsTache();

// Dans afficherMenu()
System.out.println("1. Ajouter une tâche");
```

**Après**, on a donné un nom à chaque numéro, puis on a utilisé la même constante dans les deux méthodes.

```java
private static final int OPTION_AJOUTER_TACHE = 1;

// Dans demarrer()
case OPTION_AJOUTER_TACHE -> demanderInformationsTache();

// Dans afficherMenu()
System.out.println(OPTION_AJOUTER_TACHE + ". Ajouter une tâche");
```

On a fait la même chose pour les huit options. Si un numéro doit changer, il suffit maintenant de le modifier à un seul endroit.

#### Vérification de non-régression

On a relancé les scénarios dans Git Bash sur Windows avec `bash verification/rejouer.sh`. Pour cet essai, le script utilisait UTF-8 pour les accents et tenait compte des fins de ligne Windows et Unix. **Les huit scénarios ont réussi, avec zéro échec.** On n’a observé aucun changement de comportement dans les scénarios rejoués.

### R4 — Renommer la variable `nouvelId`

**Pull request intégrée :** [#36](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/36).

#### Diagnostic

- **Responsable indiqué :** DABIE MAGBI ARMEL LAURENS. Le commit initial `2509db5` est attribué au compte `macbook-mbp` (identité non confirmée) ; les commits `7fd99aa` et `f6bd3fa` sont attribués à `armeldab`.
- **Type de mauvaise odeur :** Mysterious Name
- **Classe :** `TaskManager.java`
- **Méthode :** `chargerTaches()`
- **Emplacement dans v1.0.0 :** lignes 138 et 148.
- **Technique appliquée :** Rename Symbol (`F2`).
- **Branche :** `refactor/R4-renommer-nouvel-id`

#### Problème identifié

Dans `chargerTaches()`, la variable locale `nouvelId` prêtait à confusion : son nom laissait croire qu'elle contenait l'identifiant d'une nouvelle tâche, alors qu'elle stockait le prochain identifiant libre calculé après le rechargement des tâches existantes.

#### Avant le refactoring

```java
// Calculer le prochain ID disponible
int nouvelId = tachesChargees.stream()
    .mapToInt(Task::getId)
    .max()
    .orElse(0) + 1;

// Restaurer les tâches
this.taches.clear();
this.taches.addAll(tachesChargees);

// Mettre à jour le prochain identifiant
this.prochainId = nouvelId;
```

#### Après le refactoring

```java
// Calculer le prochain ID disponible
int prochainIdDisponible = tachesChargees.stream()
    .mapToInt(Task::getId)
    .max()
    .orElse(0) + 1;

// Restaurer les tâches
this.taches.clear();
this.taches.addAll(tachesChargees);

// Mettre à jour le prochain identifiant
this.prochainId = prochainIdDisponible;
```

#### Bénéfices

- Clarification immédiate du rôle de la variable à la lecture.
- Cohérence avec l'attribut de classe `prochainId`.
- Réduction du risque d'erreur d'attribution d'identifiant lors des évolutions futures (notamment le rechargement des données `v1.0.0`).

#### Vérifications de non-régression

Le script `./verification/rejouer.sh` a été exécuté après le renommage :

- Scénarios réussis : 8.
- Scénarios échoués : 0.
- Occurrences de `nouvelId` restantes dans `TaskManager.java` : 0.

#### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence. Le calcul et la mise à jour du prochain identifiant après rechargement restent identiques.

### R5 — Extraire la classe `TaskPropertiesCodec`

**Pull requests intégrées :** [#44](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/44) (extraction), [#45](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/45) (renommage).

**Contributions :** CHAMUQ (commits `22214aa`, `1104c89`) ; André Biongele (commit `07c2051`).

**Branches :** `R5_SEPARER_SERIALISATION`, `R5_Rename`.

**Mauvaise odeur :** classe trop chargée / faible cohésion.

**Emplacements dans v1.0.0 :** `src/taskflow/FileManager.java`, `sauvegarder()` lignes 29–70 (conversion 32–45), `charger()` lignes 74–134 (conversion et validation 87–128), `champObligatoire()` lignes 136–142.

#### Contexte

La classe `FileManager` contenait plusieurs responsabilités :

- Lecture et écriture des fichiers
- Sérialisation des objets `Task` vers des `Properties`
- Désérialisation des `Properties` vers des objets `Task`
- Validation des données des tâches chargées

Ces responsabilités possèdent des raisons d'évolution différentes et rendaient la classe plus difficile à maintenir.

#### Refactoring appliqué

Patron de refactoring utilisé : **Extract Class**

Une nouvelle classe nommée `TaskPropertiesCodec` a été ajoutée afin d'encapsuler toute la logique de conversion entre les objets `Task` et les objets `Properties` de Java.

##### Responsabilités déplacées vers TaskPropertiesCodec

- Encodage des tâches en propriétés (`encoder`)
- Décodage des propriétés en tâches (`decoder`)
- Validation des champs obligatoires
- Validation des identifiants, des titres, du nombre de propriétés et de l'intégrité des données des tâches

##### Responsabilités conservées dans FileManager

- Lecture des fichiers de propriétés
- Écriture des fichiers de propriétés
- Gestion des fichiers temporaires de sauvegarde
- Remplacement atomique des fichiers
- Conversion des erreurs de validation en `IOException`

#### Bénéfices

- Meilleur respect du principe de responsabilité unique (Single Responsibility Principle).
- Réduction de la complexité de `FileManager`.
- Meilleure séparation entre le stockage physique des données et leur conversion.
- Maintenance et évolution du format de fichier facilitées.

#### Compatibilité

Le refactoring préserve :

- Les signatures publiques de `FileManager`
- Le format de fichier `.properties` existant
- Les règles de validation existantes
- Les messages d'exception existants
- Le mécanisme de sauvegarde utilisant un fichier temporaire et un déplacement atomique

#### Vérification

Les scénarios 06 (sauvegarde) et 07 (rechargement), ainsi que les six autres scénarios historiques, réussissent sur la version intégrée du 4 décembre 2026 (8/8). Les contrôles des champs obligatoires, des identifiants dupliqués, des nombres de tâches, des titres et des dates font partie des règles de validation conservées ; les résultats individuels de chacun de ces cas de corruption ne sont pas attestés par le dernier bilan fourni.

**Impact fonctionnel :** aucun changement de comportement observé dans les huit scénarios de référence.


### R6 — Remplacer les valeurs magiques du format de persistance

**Pull request intégrée :** [#43](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/43).

#### Diagnostic

- **Responsable :** Andre Biongele (réattribution de R6).
- **Mauvaise odeur :** Magic Values.
- **Classe :** `FileManager.java`.
- **Méthodes concernées :** `sauvegarder()` et `charger()`.
- **Emplacements dans v1.0.0 :** lignes 33–44 et 91–113.
- **Technique appliquée :** Extract Constant.
- **Branche :** `refactor/r6-constantes-persistance`.

#### Problème identifié

Les clés du format de persistance étaient définies directement dans les méthodes de sauvegarde et de chargement. Cette répétition augmentait le risque d'incohérence entre la lecture et l'écriture des données. Le nombre de propriétés par tâche était également représenté par une valeur numérique littérale.

#### Avant le refactoring

```java
props.setProperty("task.count", Integer.toString(taches.size()));
```

```java
String nombre = champObligatoire(props, "task.count");
```

```java
if (props.size() != 1L + 5L * count)
```

#### Après le refactoring

Déclaration des constantes communes :

```java
private static final String CLE_NOMBRE_TACHES = "task.count";
private static final String PREFIXE_TACHE = "task.";
private static final String CLE_ID = "id";
private static final String CLE_TITRE = "titre";
private static final String CLE_PRIORITE = "priorite";
private static final String CLE_ECHEANCE = "echeance";
private static final String CLE_STATUT = "statut";

private static final long NOMBRE_CHAMPS_PAR_TACHE = 5L;
```

Utilisation dans la sauvegarde :

```java
props.setProperty(CLE_NOMBRE_TACHES,
    Integer.toString(taches.size()));
```

Utilisation dans le chargement :

```java
String nombre = champObligatoire(props, CLE_NOMBRE_TACHES);
```

Validation du nombre de propriétés :

```java
if (props.size() != 1L + NOMBRE_CHAMPS_PAR_TACHE * count)
```

#### Bénéfices

- Centralisation de la définition du format de persistance.
- Suppression des valeurs magiques ciblées.
- Réduction du risque d'incohérence entre lecture et écriture.
- Amélioration de la lisibilité et de la maintenabilité.
- Préparation de la séparation des responsabilités prévue dans R5.

#### Réalisation progressive

| Commit | Transformation |
|---|---|
| `6eb925d` | Déclaration des constantes |
| `263e9f1` | Utilisation dans la sauvegarde |
| `4540103` | Utilisation dans le chargement |

#### Vérifications de non-régression

Le filet de sécurité a été exécuté après les transformations.

Résultat final :

- Compilation réussie.
- 8 scénarios réussis.
- 0 scénario échoué.
- Rechargement des données de référence v1.0.0 réussi.

La vérification finale du 4 décembre confirme le rechargement du fichier historique et la conservation des données lors des exports. Le résultat d’une comparaison exhaustive des fichiers immédiatement après R6 n’est pas consigné ici.

#### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence.

Les valeurs originales des clés, le type numérique du calcul, les règles de validation et le mécanisme de sauvegarde par fichier temporaire sont conservés.
