# Organisation agile — TaskFlow, Groupe 22

## 1. Objectif du produit

Développer une application Java en console permettant d'ajouter, consulter, terminer et modifier des tâches, de gérer leurs priorités et échéances, de sauvegarder explicitement les données puis de les recharger automatiquement lors du démarrage suivant.

Le groupe utilise Git et GitHub pour organiser la contribution et rendre chaque décision vérifiable.

## 2. Équipe et responsabilités

| Rôle | Nom | Responsabilités |
|---|---|---|
| A — coordination et développement | ANDRE MATAKA BIONGELE | Coordination, US01, US10, US11, US13; intégration `Main`/`ConsoleUI` |
| B — développement | MAMADOU BHOYE BARRY | US02, US04, US05 |
| C — développement | DABIE MAGBI ARMEL LAURENS | US03, US09, US12, US14; persistance et erreurs |
| D — développement | ESSONINAM YVETTE ALOEYI| US06, US07, US08; gestion des échéances |
| E — développement | MARC-ANDRE CHAUMONT| integration à la console |

Ces responsabilités correspondent à la répartition initiale du MP1. Les contributions observables du MP2 sont détaillées plus bas.

## 3. Backlog du produit

Backlog principal : [GitHub Issues](https://github.com/andrebiongele/TaskFlow-Groupe22/issues).  
Tableau GitHub Projects : **[Projet TaskFlow](https://github.com/users/andrebiongele/projects/1)**.

| Récit | Fonctionnalité | Responsable | Critères d'acceptation synthétiques |
|---|---|---|---|
| US01 | Ajouter une tâche | ANDRE MATAKA BIONGELE | Titre vide refusé; ID et statut initial attribués automatiquement |
| US02 | Afficher les tâches | MAMADOU BHOYE BARRY | Liste complète et lisible; message explicite si vide |
| US03 | Gérer un fichier corrompu | DABIE MAGBI ARMEL LAURENS | Erreur explicite; aucun écrasement du fichier ni lancement du menu |
| US04 | Terminer une tâche | MAMADOU BHOYE BARRY | Statut mis à jour uniquement pour l'ID choisi; erreur si ID inconnu ou déjà terminé |
| US05 | Modifier la priorité | MAMADOU BHOYE BARRY | Valeur autorisée appliquée; priorité inchangée si saisie invalide |
| US06 | Définir une échéance | ESSONINAM YVETTE ALOEYI | Date valide enregistrée; erreur si ID inconnu ou date invalide |
| US07 | Modifier une échéance | ESSONINAM YVETTE ALOEYI | Date existante remplacée; valeur conservée si saisie invalide |
| US08 | Retirer une échéance | ESSONINAM YVETTE ALOEYI | Échéance devient absente; erreur si ID inconnu |
| US09 | Signaler un échec de sauvegarde | DABIE MAGBI ARMEL LAURENS | Erreur d'écriture capturée; aucun message de réussite trompeur |
| US10 | Quitter proprement | ANDRE MATAKA BIONGELE | Option `0` ferme le programme; choix invalide n'arrête pas le programme |
| US11 | Ajouter après rechargement | ANDRE MATAKA BIONGELE| Nouvel ID distinct des anciens; aucune tâche existante écrasée |
| US12 | Démarrer sans fichier | DABIE MAGBI ARMEL LAURENS | Liste vide; menu accessible sans erreur |
| US13 | Recharger les tâches | ANDRE MATAKA BIONGELE | Chargement automatique au démarrage; données et ID conservés |
| US14 | Sauvegarder les tâches | DABIE MAGBI ARMEL LAURENS | Commande explicite; champs conservés et fichier réutilisable |

### Priorités et estimations

Les estimations détaillées et leurs changements sont à consulter dans GitHub Projects et les Issues ; elles ne sont pas reproduites ici faute de relevé confirmé.

Justification générale du séquencement : commencer par le modèle et la création (socle), puis intégrer consultation et modifications, enfin persistance, cas d'erreur et vérifications de bout en bout.

## 4. Définition commune de « Terminé » (Definition of Done)

Un récit passe à **Terminé** seulement si :

1. Ses critères d'acceptation sont satisfaits.
2. Les validations d'entrée et cas d'erreur pertinents sont vérifiés.
3. Le code compile avec JDK 21 et le comportement est vérifié sur la version intégrée.
4. Une pull request décrit le changement, a été relue par un **autre membre**, puis fusionnée dans `main`.
5. Les résultats des vérifications et les documents concernés sont à jour.
6. L'Issue et GitHub Projects reflètent l'état réel.

États GitHub Projects : `À faire` → `En cours` → `À vérifier` → `Terminé`. Le passage à `À vérifier` intervient quand le développement est soumis à la revue; à `Terminé` après acceptation et intégration.

## 5. Itérations

### Itération 1 — Première application utilisable

**Objectif planifié :** construire l'architecture partagée et permettre la création/consultation/terminaison des tâches dans l'application console.

**Récits initialement planifiés :** US01 (A), US02/US04 (B), US06 (D), US10 (A). La préparation technique de la persistance est parallèle.

**Travaux et traces :** création des classes et contrats; branche d'initialisation; PR de US01; premières démonstrations et corrections de code.

**Résultat documenté :** les fonctionnalités de création (US01) et de sortie (US10) disposent de résultats manuels consignés dans `verification.md`. Le compte rendu détaillé de revue d’itération n’est pas disponible dans les traces utilisées.

**Rétrospective / amélioration retenue :** l'équipe a rencontré des incohérences de signatures (`Status`/`Statut`, `terminer(...)`) et des problèmes de branches divergentes. L'amélioration mise en place est de partir de la dernière version de `main` et de vérifier les contrats communs avant les fusions. Cette pratique est documentée comme décision de travail, sans compte rendu formel de rétrospective disponible.

### Itération 2 — Gestion complète, persistance et robustesse

**Objectif planifié :** compléter les modifications de tâches, la sauvegarde, le rechargement et la gestion des erreurs.

**Récits sélectionnés :** US03, US05, US07, US08, US09, US11, US12, US13 et US14.

**Travaux :** intégration du `FileManager`, chargement dans `Main`, gestion des identifiants après rechargement, complétion du menu, scénarios d'erreur et documentation.

**Version obtenue :** `v1.0.0` (commit `2afcd22`), référence historique du MP2. Les résultats manuels documentés des US11 et US13 et le filet de sécurité de huit scénarios figurent dans `verification.md`.

**Décisions techniques documentées :** sauvegarde explicite, rechargement automatique, recalcul du prochain identifiant et gestion des erreurs ; aucun compte rendu formel de rétrospective n’est reproduit.

## 6. Processus Git/GitHub

1. Choisir une Issue et la déplacer vers `En cours`.
2. Depuis `main` à jour, créer une branche nommée selon la fonctionnalité.
3. Réaliser des commits cohérents et expliquer les changements.
4. Ouvrir une Pull Request liée à l'Issue.
5. Faire relire par une autre personne; corriger les remarques.
6. Vérifier compilation et tests d'intégration avant fusion dans `main`.
7. Fusionner, fermer l'Issue si terminée et mettre à jour GitHub Projects.

## 7. Décisions techniques et ajustements documentés

- Application **console Java 21**, sans interface graphique ou base de données.
- Conventions retenues : `Status`, `getStatus()` et `Task.terminer()` sans paramètre.
- Persistance locale : Java `Properties` en UTF-8, chemin `data/tasks.properties`.
- Sauvegarde **explicite** via le menu; rechargement automatique au démarrage.
- Protection de la liste interne par `List.copyOf(...)` lors de la consultation.
- Contrats communs documentés dans [`architecture.md`](architecture.md).
- Les conflits Git sont résolus sans supprimer les fonctionnalités fusionnées par d'autres membres, avec compilation et tests après résolution.

## 8. Mini-projet 2 — Préparation du filet de sécurité

- Objectif : disposer de références reproductibles avant les refactorings.
- Travail réalisé : tag v1.0.0, branche test/filet-securite, huit scénarios, sorties de référence, fichier de données fictives produit par v1.0.0 et script Bash de rejeu isolé.
- Résultat observé le 25 novembre 2026 : 8 scénarios réussis, 0 échec.
- Responsable de la préparation : A ; les scénarios sont disponibles pour tous les membres.
- PR intégrée : [#29](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/29). Le numéro de l’Issue associée n’est pas confirmé.
- Règle de travail : rejouer les huit scénarios après chaque petit pas et avant chaque PR de refactoring ; séparer les corrections fonctionnelles des refactorings.

## 9. Mini-projet 2 — Maintenance, évolution et distribution

### Objectifs

Le mini-projet 2 poursuit le développement de TaskFlow en améliorant la qualité du code, la reproductibilité de la construction, l'observabilité et la distribution de l'application.

### Organisation des travaux

| Volet | Travail réalisé |
|---|---|
| A | Filet de sécurité et six refactorings |
| B | Migration vers Maven et intégration de Maven Wrapper |
| C1 | Intégration de SLF4J et Logback |
| C2 | Exportation Excel avec Apache POI |
| C3 | Analyse des dépendances et de leur impact |
| D | Construction d'un Fat JAR et préparation de la livraison |

### Organisation Git

Les travaux ont été organisés en branches dédiées, avec des commits progressifs et des Pull Requests.

Les références historiques de la version v1.0.0 ont été conservées afin de vérifier l'absence de régressions lors des transformations.

Les modifications fonctionnelles, notamment l'exportation Excel, ont été distinguées des refactorings.

### Extension du backlog

| User Story | Fonctionnalité | Responsable de l'implémentation |
|---|---|---|
| US15 | Exporter les tâches vers Excel | André Mataka Biongele |
| US16 | Choisir la destination et gérer les erreurs d'exportation | André Mataka Biongele |

Les nouvelles fonctionnalités ont été accompagnées de critères d'acceptation et de tests reproductibles.

### Décisions techniques du MP2

- Maven Wrapper pour garantir la reproductibilité de la construction.
- Java 21 comme version cible.
- SLF4J et Logback pour la journalisation technique.
- Apache POI pour la génération des fichiers Excel.
- Adaptateur Log4j vers SLF4J pour unifier la journalisation.
- Maven Shade pour produire une archive exécutable autonome.
- Conservation du format de persistance de la version initiale.
- Séparation des responsabilités entre ConsoleUI, TaskManager, FileManager, TaskPropertiesCodec et ExcelExporter.

### Résultat technique

La version 1.1.0 dispose d'un Fat JAR d'environ 20 Mio, exécutable sans Maven ni bibliothèques séparées.

Les travaux de maintenance et d'évolution ont permis de conserver les fonctionnalités historiques tout en introduisant de nouvelles capacités d'exportation et de diagnostic.

### Backlog technique réalisé et traces GitHub

| Travail | Réalisation intégrée | Pull requests |
|---|---|---|
| A — Filet de sécurité | 8 scénarios historiques, fixture et rejeu | [#29](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/29) |
| A — R1 et R2 | Méthodes extraites dans ConsoleUI | [#38](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/38), [#37](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/37) |
| A — R3 | Constantes du menu | [#39](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/39) |
| A — R4 | Renommage du prochain identifiant | [#36](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/36) |
| A — R5 | Séparation des responsabilités de persistance | [#44](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/44), [#45](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/45) |
| A — R6 | Constantes du format de persistance | [#43](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/43) |
| B | Migration Maven et Wrapper | [#46](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/46) |
| C1 | Journalisation SLF4J/Logback | [#48](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/48) |
| C2/C3 | US15 et US16, export Excel, analyse des dépendances | [#52](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/52) |
| D | Version 1.1.0, Fat JAR, documentation | [#54](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/54) |
| D | Script de vérification Windows | [#53](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/53) |

Les Issues et le tableau de suivi restent accessibles depuis [GitHub Issues](https://github.com/andrebiongele/TaskFlow-Groupe22/issues) et [GitHub Projects](https://github.com/users/andrebiongele/projects/1). Les liens individuels des Issues et les estimations ne sont pas reproduits faute de numéros et de valeurs confirmés.

### Contributions individuelles (MP2)

| Membre / compte | Contributions vérifiables à partir des traces disponibles |
|---|---|
| André Mataka Biongele (`andre`, `André Biongele`) | Coordination, filet de sécurité [#29](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/29), R1 [#38](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/38), R2 [#37](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/37), R6 [#43](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/43), renommage associé à R5 [#45](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/45), migration Maven [#46](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/46), journalisation [#48](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/48), export US15/US16 et dépendances [#52](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/52), packaging et documentation [#54](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/54), intégration et verification finale |
| Mamadou Bhoye Barry | Responsabilités MP1 : US02, US04, US05, dépendances|
| Dabie Magbi Armel Laurens | Responsable indiqué pour R4 [#36](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/36) ; modifications complémentaires de `TaskManager` attribuées au compte `armeldab` (commits `7fd99aa`, `f6bd3fa`). Et auteur du commit initial `2509db5`, journalisation. |
| Essoninam Yvette Aloeyi | R3, constantes du menu, [#39](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/39) (commit `4d782c4`, compte `yvette ALOEYI`). Mise à jour du script rejouer.sh sur windows, Export sur excel. |
| Marc-André Chaumont | Les contributions du compte `CHAMUQ` sont identifiées ci-dessous ; l'association de ce compte au nom civil doit être confirmée par l'équipe. |
| Compte `CHAMUQ` | Extraction de classe R5 [#44](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/44) et commit complémentaire `1104c89`, travail initial sur les dépendances (`4e9c053`, non conservé tel quel après la PR [#42](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/42)), vérification Windows [#53](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/53). |


### Livraison et validation

La base MP1 est `v1.0.0` (`2afcd22f5c57b7528850f32821b61da6afdd8fbe`). Le commit de code validé pour le MP2 le 4 décembre est `84bc758d9d085f1763eb21be5c32cf6b755a7b23`. Sur cette version, le build Maven réussit, les huit scénarios historiques donnent 8/8 et les tests d'export réussissent. Le démarrage du Fat JAR téléchargé depuis GitHub a également été confirmé manuellement.

- [Release v1.1.0](https://github.com/andrebiongele/TaskFlow-Groupe22/releases/tag/v1.1.0) : Fat JAR `taskflow-1.1.0.jar`.
- La version finale de la documentation peut faire l'objet d'un commit distinct, sans changement de code ; le commit de code testé reste celui indiqué ci-dessus.
- Le commit réellement associé au tag de livraison doit être relevé avec `git rev-parse 'v1.1.0^{commit}'` et comparé à `git ls-remote --tags origin 'refs/tags/v1.1.0*'`.
- L'archive Moodle doit être produite à partir du tag de livraison, et non d'un répertoire de travail modifié. Le tag, le JAR publié, les sources et l'archive doivent rester cohérents.

Les résultats non attestés sont explicitement distingués dans [verification.md](verification.md). La note individuelle relève de l'évaluation des contributions réellement observables.

### Contribution complémentaire au volet C2

ESSONINAM YVETTE ALOEYI — branche feature/export-excel-yvette.

Amélioration de la présentation des classeurs Excel :
- Fixation de la ligne des en-têtes.
- Ajout de filtres automatiques.
- Ajustement automatique de la largeur des colonnes.

La structure des données et la logique métier sont conservées.
