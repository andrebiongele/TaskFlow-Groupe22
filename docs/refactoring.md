Refactoring — Mini-projet 2

1. Filet de sécurité avant refactoring

Objectif et version de référence

Avant toute modification du code, nous avons construit un filet de sécurité pour vérifier que les refactorings n'altèrent pas le comportement observable de TaskFlow. Le tag annoté v1.0.0, poussé sur GitHub, pointe vers le commit 2afcd22 utilisé comme référence du mini-projet 1. Les scénarios ont été préparés sur la branche test/filet-securite. La correspondance de ce commit avec la remise Moodle doit être conservée/vérifiée par l'équipe.

Organisation des fichiers

verification/
├── scenarios/    # Saisies utilisateur : 8 fichiers .txt
├── references/   # Sorties console produites par v1.0.0
├── donnees/      # tasks-v1.0.0.properties
└── rejouer.sh    # Compilation, exécution et comparaison

Les saisies sont redirigées vers l'entrée standard avec <. Les sorties standard et d'erreur sont enregistrées avec > ... 2>&1. Les références ne sont pas régénérées lors d'un refactoring.

Reproductibilité

Le script compile les sources Java en UTF-8 dans un dossier temporaire. Chaque scénario est lancé dans un sous-dossier isolé, de sorte que data/tasks.properties est absent au départ, sauf pour le scénario 07. Ce dernier reçoit une copie du fichier verification/donnees/tasks-v1.0.0.properties, réellement produit par la version initiale lors du scénario 06. Les données de travail habituelles ne sont pas modifiées. Les fichiers temporaires sont supprimés à la fin par trap.

Depuis la racine du dépôt, avec Java 21 et Bash :
./verification/rejouer.sh
Le script utilise diff -u pour comparer chaque sortie à sa référence. Une exécution Java non réussie ou une différence entraîne un échec du scénario. Le script renvoie 0 si tous les scénarios réussissent, 1 si au moins un échoue. Une erreur de préparation/compilation peut interrompre le script plus tôt.

Résultat initial

Le 25 novembre 2026, l'exécution locale a produit le bilan suivant :
Scénarios réussis : 8
Scénarios échoués : 0

Les huit sorties sont donc reproductibles sur la version de départ. Ce résultat constitue la référence initiale, et non la validation de refactorings encore à effectuer. Voir le tableau détaillé dans le document de vérification.

Règle de travail pour la suite

Après chaque petit pas de refactoring, exécuter ./verification/rejouer.sh et vérifier le bilan avant le commit. Chaque PR de refactoring doit préciser « Aucun changement de comportement », les scénarios rejoués et leurs résultats. Si un changement de comportement est nécessaire, le traiter dans une Issue et une PR fix/… séparées et justifier la mise à jour des références. Après ajout d'une fonctionnalité (export Excel), distinguer les différences intentionnelles des régressions ; conserver la référence historique et documenter les adaptations nécessaires.

Le script actuel compare les sorties console, pas le contenu des fichiers de sauvegarde. Le fichier produit au scénario 06 a été contrôlé manuellement. Une comparaison des propriétés (sans le commentaire horodaté ni dépendance à l'ordre des clés) reste à automatiser. Lors de la migration Maven, adapter la compilation et l'exécution du script sans altérer les attentes fonctionnelles.

2. Diagnostic et refactorings 
Après fusion du filet de sécurité, relever au moins six mauvaises odeurs, appartenant à au moins quatre types, avec les emplacements au commit v1.0.0, leurs conséquences et les corrections prévues. Réaliser les six refactorings et documenter au moins quatre extraits avant/après avec liens vers les PR. Ne pas présenter ces travaux comme déjà réalisés.

## R2 — Centralisation de la conversion des priorités

### Diagnostic

- **Responsable :** Andre Biongele
- **Type de mauvaise odeur :** Duplicated Code
- **Classe :** `ConsoleUI.java`
- **Emplacement dans v1.0.0 :** lignes 102–103 et 260–261.
- **Technique appliquée :** Extract Method.
- **Branche :** `refactor/r2-conversion-priorite`

### Problème identifié

La logique de conversion des chaînes de caractères en valeurs de l'énumération Priorite était dupliquée dans les méthodes demanderInformationsTache() et demanderModificationPriorite(). Cette duplication augmentait le risque d'incohérence lors de modifications futures.

### Avant le refactoring

Les deux méthodes effectuaient indépendamment la conversion suivante :

```java
Priorite.valueOf(saisiePriorite
    .toUpperCase(Locale.ROOT)
    .replace('É', 'E'));
```

### Après le refactoring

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

### Bénéfices

- Suppression de la duplication.
- Respect du principe DRY.
- Amélioration de la maintenabilité.
- Centralisation de la règle de conversion.
- Conservation des règles de validation propres à chaque fonctionnalité.

### Vérifications de non-régression

Le script `./verification/rejouer.sh` a été exécuté après les modifications.

- Scénarios réussis : 8.
- Scénarios échoués : 0.
- Nombre d'occurrences de Priorite.valueOf() dans ConsoleUI : 1.
- Nombre d'appels à convertirPriorite() : 2.

### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence. La priorité par défaut, les messages d'erreur et les mécanismes d'annulation sont conservés.

## R1 — Simplification de la méthode de création de tâche

### Diagnostic

- **Responsable :** Andre Biongele
- **Mauvaise odeur :** Long Method
- **Classe :** `ConsoleUI.java`
- **Méthode :** `demanderInformationsTache()`
- **Emplacement dans v1.0.0 :** lignes 77–134.
- **Technique appliquée :** Extract Method
- **Branche :** `refactor/r1-extraire-methodes-ajout`

### Problème identifié

La méthode demanderInformationsTache() regroupait plusieurs opérations : lecture des saisies, validation, conversion de l'échéance, création de la tâche, affichage de la confirmation et gestion des exceptions.

Cette concentration de responsabilités rendait la méthode plus difficile à lire et à maintenir.

### Première transformation — Conversion de l'échéance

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

### Deuxième transformation — Création et confirmation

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

### Bénéfices

- Réduction de la complexité de la méthode principale.
- Amélioration de la lisibilité.
- Meilleure séparation des opérations.
- Utilisation de méthodes aux responsabilités explicites.
- Conservation du flux de contrôle initial.

### Vérifications de non-régression

Le refactoring a été réalisé progressivement, avec une exécution du filet de sécurité après chaque transformation.

| Commit | Transformation | Réussites | Échecs |
|---|---|---:|---:|
| f0d4e71 | Extraction de la conversion de l'échéance | 8 | 0 |
| 1f52959 | Extraction de la création et de la confirmation | 8 | 0 |

Les sorties de référence sont restées inchangées selon les comparaisons effectuées par le script.

### Impact fonctionnel

Aucun changement de comportement observé dans les scénarios de référence.

L'ordre des saisies, les messages, les annulations, les exceptions et les instructions de contrôle sont conservés.

## R3 — Remplacer les nombres magiques du menu

### Diagnostic

- **Mauvaise odeur** — Nombres magiques.
- **Emplacement dans `v1.0.0`** — `src/taskflow/ConsoleUI.java`, dans `demarrer()` (lignes 34–47) et `afficherMenu()` (lignes 51–64).
- **Technique appliquée** — Extraction de constantes (*Extract Constant*).

Les numéros du menu étaient écrits deux fois, dans le `switch` qui lance les actions et dans le texte affiché. Si on changeait un numéro à un seul endroit, le choix affiché pouvait ne plus correspondre à la bonne action.

### Avant et après le refactoring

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

### Vérification de non-régression

On a relancé les scénarios dans Git Bash sur Windows avec `bash verification/rejouer.sh`. Pour cet essai, le script utilisait UTF-8 pour les accents et tenait compte des fins de ligne Windows et Unix. **Les huit scénarios ont réussi, avec zéro échec.** On n’a observé aucun changement de comportement dans les scénarios rejoués.


## R6 — Séparer la sérialisation de la gestion des fichiers

### Diagnostic

- **Responsable :** Andre Biongele (réattribution de R6).
- **Mauvaise odeur :** Magic Values.
- **Classe :** `FileManager.java`.
- **Méthodes concernées :** `sauvegarder()` et `charger()`.
- **Emplacements dans v1.0.0 :** lignes 33–44 et 91–113.
- **Technique appliquée :** Extract Constant.
- **Branche :** `refactor/r6-constantes-persistance`.

### Problème identifié

Les clés du format de persistance étaient définies directement dans les méthodes de sauvegarde et de chargement. Cette répétition augmentait le risque d'incohérence entre la lecture et l'écriture des données. Le nombre de propriétés par tâche était également représenté par une valeur numérique littérale.

### Avant le refactoring

```java
props.setProperty("task.count", Integer.toString(taches.size()));
```

```java
String nombre = champObligatoire(props, "task.count");
```

```java
if (props.size() != 1L + 5L * count)
```

### Après le refactoring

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

### Bénéfices

- Centralisation de la définition du format de persistance.
- Suppression des valeurs magiques ciblées.
- Réduction du risque d'incohérence entre lecture et écriture.
- Amélioration de la lisibilité et de la maintenabilité.
- Préparation de la séparation des responsabilités prévue dans R5.

### Réalisation progressive

| Commit | Transformation |
|---|---|
| `6eb925d` | Déclaration des constantes |
| `263e9f1` | Utilisation dans la sauvegarde |
| `4540103` | Utilisation dans le chargement |

### Vérifications de non-régression

Le filet de sécurité a été exécuté après les transformations.

Résultat final :

- Compilation réussie.
- 8 scénarios réussis.
- 0 scénario échoué.
- Rechargement des données de référence v1.0.0 réussi.

Comparaison complémentaire des fichiers de persistance : résultat à renseigner.

### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence.

Les valeurs originales des clés, le type numérique du calcul, les règles de validation et le mécanisme de sauvegarde par fichier temporaire sont conservés.

# Refactoring - Extract Class (TaskPropertiesCodec)

## Contexte

La classe `FileManager` contenait plusieurs responsabilités :

- Lecture et écriture des fichiers
- Sérialisation des objets `Task` vers des `Properties`
- Désérialisation des `Properties` vers des objets `Task`
- Validation des données des tâches chargées

Ces responsabilités possèdent des raisons d'évolution différentes et rendaient la classe plus difficile à maintenir.

## Refactoring appliqué

Patron de refactoring utilisé : **Extract Class**

Une nouvelle classe nommée `TaskPropertiesCodec` a été ajoutée afin d'encapsuler toute la logique de conversion entre les objets `Task` et les objets `Properties` de Java.

### Responsabilités déplacées vers TaskPropertiesCodec

- Encodage des tâches en propriétés (`encoder`)
- Décodage des propriétés en tâches (`decoder`)
- Validation des champs obligatoires
- Validation des identifiants, des titres, du nombre de propriétés et de l'intégrité des données des tâches

### Responsabilités conservées dans FileManager

- Lecture des fichiers de propriétés
- Écriture des fichiers de propriétés
- Gestion des fichiers temporaires de sauvegarde
- Remplacement atomique des fichiers
- Conversion des erreurs de validation en `IOException`

## Bénéfices

- Meilleur respect du principe de responsabilité unique (Single Responsibility Principle).
- Réduction de la complexité de `FileManager`.
- Meilleure séparation entre le stockage physique des données et leur conversion.
- Maintenance et évolution du format de fichier facilitées.

## Compatibilité

Le refactoring préserve :

- Les signatures publiques de `FileManager`
- Le format de fichier `.properties` existant
- Les règles de validation existantes
- Les messages d'exception existants
- Le mécanisme de sauvegarde utilisant un fichier temporaire et un déplacement atomique

## Vérification

Les scénarios de non-régression suivants ont été validés :

- Sauvegarde réussie des tâches
- Chargement réussi d'un fichier de tâches valide
- Retour d'une liste vide lorsqu'aucun fichier n'existe
- Détection des propriétés obligatoires manquantes
- Détection des identifiants dupliqués
- Détection d'un nombre de tâches invalide
- Détection des titres vides
- Détection des dates invalides
- Conservation du comportement des exceptions en présence de fichiers corrompus


## R4 — Renommer la variable `nouvelId`

### Diagnostic

- **Responsable :** DABIE MAGBI ARMEL LAURENS
- **Type de mauvaise odeur :** Mysterious Name
- **Classe :** `TaskManager.java`
- **Méthode :** `chargerTaches()`
- **Emplacement dans v1.0.0 :** lignes 138 et 148.
- **Technique appliquée :** Rename Symbol (`F2`).
- **Branche :** `refactor/R4-renommer-nouvel-id`
- **Issue / Pull Request :** Issue #33 — https://github.com/andrebiongele/TaskFlow-Groupe22/pull/XX

### Problème identifié

Dans `chargerTaches()`, la variable locale `nouvelId` prêtait à confusion : son nom laissait croire qu'elle contenait l'identifiant d'une nouvelle tâche, alors qu'elle stockait le prochain identifiant libre calculé après le rechargement des tâches existantes.

### Avant le refactoring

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

### Après le refactoring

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

### Bénéfices

- Clarification immédiate du rôle de la variable à la lecture.
- Cohérence avec l'attribut de classe `prochainId`.
- Réduction du risque d'erreur d'attribution d'identifiant lors des évolutions futures (notamment le rechargement des données `v1.0.0`).

### Vérifications de non-régression

Le script `./verification/rejouer.sh` a été exécuté après le renommage :

- Scénarios réussis : 8.
- Scénarios échoués : 0.
- Occurrences de `nouvelId` restantes dans `TaskManager.java` : 0.

### Impact fonctionnel

Aucun changement de comportement observé dans les huit scénarios de référence. Le calcul et la mise à jour du prochain identifiant après rechargement restent identiques.
