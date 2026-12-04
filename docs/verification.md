
# Vérification de TaskFlow

## US01 — Création d'une tâche

Responsable : A
Type : Vérifications manuelles
Version : Itération 1

| Test | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| T01 | Titre : Réviser Java, priorité : ELEVEE, échéance : 2026-10-20 | Tâche créée avec un identifiant positif | Réussi | Réussi |
| T02 | Titre valide, priorité et échéance omises | Priorité NORMALE, statut A_FAIRE, aucune échéance | Réussi | Réussi |
| T03 | Titre composé uniquement d'espaces | Ajout refusé | Réussi | Réussi |
| T04 | Priorité URGENTE | Priorité refusée, saisie corrigeable ou annulable | Réussi | Réussi |
| T05 | Échéance 2026-02-30 | Date invalide refusée | Réussi | Réussi |

## Observations

Les vérifications portent sur la création de tâches
depuis l'application Java en console.

Les résultats observés doivent être consignés après
l'exécution de chaque scénario.

## US10 — Quitter proprement l'application

**Objectif :** permettre à l'utilisateur de fermer l'application avec l'option `0`, sans exception ni blocage.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US10-T01 | Au menu principal, saisir `0`. | Le message « Au revoir ! » s'affiche et l'application se termine normalement. | Réussi |
| US10-T02 | Au menu principal, saisir `99`. | Un message « Erreur : option invalide. » s'affiche et le menu réapparaît. | Réussi |
| US10-T03 | Ajouter une tâche valide avec l'option `1`, puis saisir `0`. | La tâche est créée et l'application se termine normalement après l'affichage du message de sortie. | Réussi |

**Bilan US10 :** les trois scénarios ci-dessus ont été exécutés avec succès. L'option `0` quitte la boucle du menu via `return`. Une sauvegarde automatique n'est pas attendue dans cette User Story.

## US06 — Ajouter une échéance
**Précondition :** créer une tâche dans l'application et relever son identifiant.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US06-T01 | Choisir l'option de gestion des échéances, saisir l'identifiant existant et `2026-10-20`. | Message confirmant l'enregistrement de l'échéance. | À vérifier |
| US06-T02 | Saisir une date passée valide, par exemple `2025-01-15`. | La date est acceptée : les échéances passées sont autorisées. | À vérifier |
| US06-T03 | Saisir une date impossible, par exemple `2026-02-30`. | Message d'erreur et nouvelle possibilité de saisie ou d'annulation. | À vérifier |
| US06-T04 | Saisir un identifiant inexistant. | Message d'erreur explicite, sans modification des tâches. | À vérifier |

## US07 — Modifier une échéance

**Précondition :** disposer d'une tâche ayant déjà une échéance.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US07-T01 | Choisir l'option de gestion des échéances, saisir l'identifiant puis une autre date valide. | Message de confirmation ; la nouvelle date remplace l'ancienne. | À vérifier |
| US07-T02 | À l'invite de l'identifiant ou de la date, saisir `/annuler`. | Retour au menu principal sans modification. | À vérifier |

**Remarque sur la vérification :** le menu actuel permet de confirmer l'appel à la méthode de modification. Pour vérifier la date réellement mémorisée, utiliser l'affichage des tâches une fois US02 intégré, ou une vérification ciblée de `TaskManager`.

## US11 — Ajouter après rechargement

Responsable : ANDRE  
Type : Vérifications manuelles  
Version : Itération 2

| Test | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| T11-1 | Création de 2 tâches, sauvegarde, fermeture, redémarrage, création d’une nouvelle tâche | La nouvelle tâche reçoit un identifiant unique, supérieur au plus grand identifiant déjà chargé | Après rechargement des tâches, la nouvelle tâche a reçu un identifiant unique correct | Réussi |
| T11-2 | Fichier contenant plusieurs tâches avec identifiants existants | Aucun identifiant déjà utilisé n’est réattribué | `prochainId` a été recalculé correctement après chargement | Réussi |

## US13 — Recharger les tâches

Responsable : ANDRE  
Type : Vérifications manuelles  
Version : V1.0.0

| Test | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| T13-1 | Sauvegarde de 2 tâches, fermeture, redémarrage de l’application | Les tâches sauvegardées sont rechargées automatiquement au démarrage | L’application a affiché que 2 tâche(s) ont été chargée(s) avec succès | Réussi |
| T13-2 | Fichier de données présent et valide | Le menu s’affiche après chargement sans erreur | Le menu s’est affiché normalement après le chargement | Réussi |
| T13-3 | Fichier absent | L’application démarre avec une liste vide, sans plantage | Le démarrage fonctionne sans erreur avec une liste vide | Réussi |
| T13-4 | Fichier corrompu | Un message d’erreur est affiché et le démarrage est interrompu | Le comportement attendu a été observé | Réussi |

## Observations

Le rechargement automatique des tâches fonctionne correctement au démarrage de l’application.

Le calcul du prochain identifiant après chargement fonctionne correctement, ce qui permet d’ajouter de nouvelles tâches sans conflit d’identifiant.

## Anomalies connues

Aucune anomalie observée lors des tests de US11 et US13.

## Vérification de l'exportation Excel

Responsable : ANDRE  
Type : Vérifications manuelles 

### Évolution fonctionnelle du menu

L'introduction de US15 et US16 ajoute volontairement une nouvelle option :

```text
8. Exporter les tâches vers Excel
```

Les références historiques issues de v1.0.0 sont conservées sans modification.

Le script rejouer.sh construit une référence temporaire en ajoutant uniquement cette nouvelle option avant l'option Quitter.

La sortie réelle est ensuite comparée exactement avec cette référence adaptée.

Cette démarche permet de distinguer une évolution fonctionnelle attendue d'une régression.

### Tests des nouvelles fonctionnalités

Les fichiers verification/verifier-export.sh et verification/VerifierExcel.java permettent de vérifier :

- L'exportation avec le nom par défaut.
- L'exportation avec un nom personnalisé.
- Le refus des extensions invalides.
- Le retour au menu après annulation ou erreur.
- La journalisation des réussites et des erreurs.
- La conservation du fichier de persistance.
- La génération d'un classeur contenant uniquement les en-têtes.
- Le contenu des cellules.
- Le type et la valeur des dates Excel.
- Les échéances absentes.

### Exécution

Depuis la racine du projet :

```bash
./verification/rejouer.sh
./verification/verifier-export.sh
```

Le premier script construit l'application et vérifie les scénarios historiques. Le deuxième vérifie les fonctionnalités d'exportation Excel.

Les tests utilisent des environnements temporaires indépendants afin de ne pas modifier les données réelles de l'utilisateur.

## Vérification de la journalisation (Volet C)

### 1. Exécution des scripts de vérification
- **`./verification/rejouer.sh`** : exécution des 8 scénarios historiques de non-régression sans altération de la sortie standard (`8/8` réussis, `0` échec).
- **Script de vérification de la journalisation (`verification/<nom_du_script>.sh`)** : validation de la création de `logs/taskflow.log`, de l'enregistrement des niveaux `INFO`, `WARN` et `ERROR`, et de l'absence de données sensibles (`0` échec).

### 2. Contrôles fonctionnels et confidentialité
- **Isolation console :** aucun message Logback n'est émis sur `stdout`/`stderr` (`FileAppender` UTF-8 uniquement dans `src/main/resources/logback.xml`).
- **Niveaux journalisés :**
  - `INFO` : démarrage, nombre de tâches chargées, sauvegarde réussie, export Excel, arrêt normal.
  - `WARN` : saisies invalides refusées, identifiant inconnu (`TaskManager`), tentative de terminer une tâche déjà terminée (isolée uniquement dans `Task`).
  - `ERROR` : fichier `data/tasks.properties` corrompu ou illisible au démarrage, échec de sauvegarde ou d'export Excel.
- **Confidentialité :** seuls les identifiants (`id`) et compteurs de tâches sont enregistrés dans `logs/taskflow.log` (aucun titre de tâche).