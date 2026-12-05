# Vérification de TaskFlow

## 1. Vérifications historiques du MP1

Les tableaux ci-dessous conservent les résultats historiques documentés. Les cas individuels non confirmés ne sont pas transformés en réussites sur la seule base du bilan global.

### US01 — Création d'une tâche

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

### Observations

Les vérifications portent sur la création de tâches
depuis l'application Java en console.

Les résultats observés consignés ci-dessus correspondent aux vérifications historiques.

### US10 — Quitter proprement l'application

**Objectif :** permettre à l'utilisateur de fermer l'application avec l'option `0`, sans exception ni blocage.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US10-T01 | Au menu principal, saisir `0`. | Le message « Au revoir ! » s'affiche et l'application se termine normalement. | Réussi |
| US10-T02 | Au menu principal, saisir `99`. | Un message « Erreur : option invalide. » s'affiche et le menu réapparaît. | Réussi |
| US10-T03 | Ajouter une tâche valide avec l'option `1`, puis saisir `0`. | La tâche est créée et l'application se termine normalement après l'affichage du message de sortie. | Réussi |

**Bilan US10 :** les trois scénarios ci-dessus ont été exécutés avec succès. L'option `0` quitte la boucle du menu via `return`. Une sauvegarde automatique n'est pas attendue dans cette User Story.

### US06 — Ajouter une échéance
**Précondition :** créer une tâche dans l'application et relever son identifiant.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US06-T01 | Choisir l'option de gestion des échéances, saisir l'identifiant existant et `2026-10-20`. | Message confirmant l'enregistrement de l'échéance. | À vérifier |
| US06-T02 | Saisir une date passée valide, par exemple `2025-01-15`. | La date est acceptée : les échéances passées sont autorisées. | À vérifier |
| US06-T03 | Saisir une date impossible, par exemple `2026-02-30`. | Message d'erreur et nouvelle possibilité de saisie ou d'annulation. | À vérifier|
| US06-T04 | Saisir un identifiant inexistant. | Message d'erreur explicite, sans modification des tâches. | À vérifier |

### US07 — Modifier une échéance

**Précondition :** disposer d'une tâche ayant déjà une échéance.

| Référence | Scénario de vérification manuelle | Résultat attendu | Résultat |
|---|---|---|---|
| US07-T01 | Choisir l'option de gestion des échéances, saisir l'identifiant puis une autre date valide. | Message de confirmation ; la nouvelle date remplace l'ancienne. | À vérifier |
| US07-T02 | À l'invite de l'identifiant ou de la date, saisir `/annuler`. | Retour au menu principal sans modification. | À vérifier |

**Remarque sur la vérification :** le menu actuel permet de confirmer l'appel à la méthode de modification. Pour vérifier la date réellement mémorisée, utiliser l'affichage des tâches ou une vérification ciblée de `TaskManager`.

### US11 — Ajouter après rechargement

Responsable : ANDRE  
Type : Vérifications manuelles  
Version : Itération 2

| Test | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| T11-1 | Création de 2 tâches, sauvegarde, fermeture, redémarrage, création d’une nouvelle tâche | La nouvelle tâche reçoit un identifiant unique, supérieur au plus grand identifiant déjà chargé | Après rechargement des tâches, la nouvelle tâche a reçu un identifiant unique correct | Réussi |
| T11-2 | Fichier contenant plusieurs tâches avec identifiants existants | Aucun identifiant déjà utilisé n’est réattribué | `prochainId` a été recalculé correctement après chargement | Réussi |

### US13 — Recharger les tâches

Responsable : ANDRE  
Type : Vérifications manuelles  
Version : V1.0.0

| Test | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| T13-1 | Sauvegarde de 2 tâches, fermeture, redémarrage de l’application | Les tâches sauvegardées sont rechargées automatiquement au démarrage | L’application a affiché que 2 tâche(s) ont été chargée(s) avec succès | Réussi |
| T13-2 | Fichier de données présent et valide | Le menu s’affiche après chargement sans erreur | Le menu s’est affiché normalement après le chargement | Réussi |
| T13-3 | Fichier absent | L’application démarre avec une liste vide, sans plantage | Le démarrage fonctionne sans erreur avec une liste vide | Réussi |
| T13-4 | Fichier corrompu | Un message d’erreur est affiché et le démarrage est interrompu | Le comportement attendu a été observé | Réussi |

### Observations

Le rechargement automatique des tâches fonctionne correctement au démarrage de l’application.

Le calcul du prochain identifiant après chargement fonctionne correctement, ce qui permet d’ajouter de nouvelles tâches sans conflit d’identifiant.

### Anomalies connues

Aucune anomalie observée lors des tests de US11 et US13.

## 2. Vérification de l’exportation Excel

Responsable : ANDRE  
Type : Vérifications scriptées (`verifier-export.sh` et `VerifierExcel.java`)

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

## 3. Non-régression (La toute dernière validation du 4 décembre 2026)

**Commit testé :** `84bc758d9d085f1763eb21be5c32cf6b755a7b23` (PR [#53](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/53), après intégration du packaging [#54](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/54)). Maven Wrapper, Java cible 21, version du projet 1.1.0, Maven Shade 3.6.2. Le répertoire de travail Git était propre et synchronisé avec `origin/main`.

| Scénario | Données utilisées / état de départ | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 01-liste-vide.txt | Fichier absent ; consultation | Liste vide, sortie conforme | REUSSI | Réussi |
| 02-ajout-valide.txt | Fichier absent ; création valide | Tâche créée, sortie conforme | REUSSI | Réussi |
| 03-priorite.txt | Fichier absent ; création et gestion de priorité | Modification conforme | REUSSI | Réussi |
| 04-echeance.txt | Fichier absent ; gestion d'échéance | Comportement conforme à la référence | REUSSI | Réussi |
| 05-status.txt | Fichier absent ; gestion du statut | Comportement conforme à la référence | REUSSI | Réussi |
| 06-sauvegarde.txt | Fichier absent ; création et sauvegarde | Confirmation conforme | REUSSI | Réussi |
| 07-rechargement.txt | Copie de `verification/donnees/tasks-v1.0.0.properties` | Rechargement des données historiques, sortie conforme | REUSSI | Réussi |
| 08-erreurs.txt | Fichier absent ; saisies invalides | Erreurs et navigation conformes | REUSSI | Réussi |

Les fichiers de saisies exacts se trouvent dans `verification/scenarios/`. La fixture du scénario 07 contient deux tâches historiques : ID 1 « Verifier le serveur », priorité ELEVEE, statut TERMINEE, échéance 2026-12-15 ; ID 2 « Mettre a jour la documentation », priorité NORMALE, statut A_FAIRE, échéance absente.

```text
BUILD SUCCESS
Scénarios réussis : 8
Scénarios échoués : 0
```

## 4. Tests complémentaires MP2

| Test | Données / procédure | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| Export nominal | Fixture de deux tâches ; option 8 ; destination par défaut et `rapport.xlsx` | Fichiers .xlsx, en-têtes et valeurs exactes | Destinations et contenu des deux tâches validés par les scripts | Réussi |
| Échéances Excel | Une date et une échéance absente | Cellule de date valide et cellule vide | Contenu contrôlé par VerifierExcel.java | Réussi |
| Liste vide | Aucun fichier de données, option 8 | Classeur contenant seulement les en-têtes | Export d'une liste vide validé | Réussi |
| Extension invalide | `rapport.pdf` | Refus explicite, avertissement WARN | Destinations/extensions et journal validés | Réussi |
| Annulation | `/annuler` | Retour au menu sans export | Interaction utilisateur validée | Réussi |
| Échec d'export | `dossier-inexistant/rapport.xlsx` | Erreur explicite, ERROR avec exception, aucun succès | Journalisation et interaction validées | Réussi |
| Conservation des données | Fixture historique avant et après export | Fichier de persistance inchangé | Conservation des données validée | Réussi |
| Journal de l'export | Exports valides, destination invalide et échec d'écriture | INFO, WARN et ERROR dans le journal | Test de journalisation réussi | Réussi |
| Construction locale | `./verification/rejouer.sh` | Construction Maven, JAR exécutable | BUILD SUCCESS ; 8/8 | Réussi |
| Fat JAR de la release | JAR téléchargé, copié dans un dossier temporaire ; `java -jar taskflow-1.1.0.jar` | Démarrage sans Maven ni bibliothèques séparées | Démarrage confirmé manuellement le 4 décembre | Réussi pour le démarrage |
| Construction depuis un clone neuf | Cloner la version livrée, exécuter les scripts | BUILD SUCCESS et 8/8, export validé | Résultat de ce clone non fourni | Non attesté |
| Ouverture dans Excel/LibreOffice | Ouvrir le classeur exporté | En-têtes et valeurs visibles | Lecture POI validée ; ouverture graphique non confirmée | Partiellement vérifié |
| Journal complet hors export | Démarrage, arrêt, chargement, sauvegarde, erreurs de saisie et métier | Niveaux requis, absence de contenu personnel et de sortie technique en console | Les tests de rejeu et d'export réussissent ; relevé exhaustif de tous les événements non fourni | Partiellement vérifié |
| Message Log4j | Export Excel avec redirection Log4j vers SLF4J | Aucun avertissement Log4j en console | Tests d'interaction et journal d'export réussis ; contrôle isolé non consigné | Partiellement vérifié |
| Script Windows | `verification/vérificationFATJAR.bat` (PR [#53](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/53)) | Exécution autonome sur Windows | Script intégré ; résultat Windows final non fourni | Non attesté |

### Bilan observé de l'export

```text
REUSSI : destinations et extensions
REUSSI : journalisation INFO, WARN et ERROR
REUSSI : interaction utilisateur
REUSSI : conservation des donnees
REUSSI : contenu des deux tâches
REUSSI : export d'une liste vide
Tous les tests d'export ont reussi.
```

Les avertissements Maven Shade liés à `module-info.class` et aux ressources communes aux bibliothèques n'ont pas interrompu la construction. Maven Surefire indique `No tests to run` : les vérifications du MP2 sont réalisées par les scripts et les essais manuels, pas par une suite JUnit. Le résultat final ne prouve pas l'exécution de tous les essais individuels antérieurs non consignés.

## 5. Reproduire les vérifications

```bash
./verification/rejouer.sh && ./verification/verifier-export.sh
java -jar target/taskflow-1.1.0.jar
```

Depuis un dossier indépendant contenant uniquement le JAR téléchargé :

```bash
java -jar taskflow-1.1.0.jar
```

La sauvegarde explicite se trouve dans `data/tasks.properties`, le journal dans `logs/taskflow.log` et l'export par défaut dans `tasks.xlsx`, relativement au répertoire courant de lancement. Un autre chemin d'export peut être saisi. Les données réelles ne doivent pas être utilisées pour les scénarios de test.
