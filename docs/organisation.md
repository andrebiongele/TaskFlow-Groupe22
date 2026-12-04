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

Chaque membre contribue aussi aux tests manuels, discussions, revues de code et documentation.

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

Ne pas inventer des estimations après coup : reporter celles qui ont été **vraiment discutées dans le GitHub Project**. Si une estimation a changé, conserver la justification dans les commentaires de l'Issue ou dans le compte rendu d'itération.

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

**Résultat observé, démonstration, écarts et revue d'itération :** **[À compléter à partir des commits et essais réellement effectués]**.

**Rétrospective / amélioration retenue :** l'équipe a rencontré des incohérences de signatures (`Status`/`Statut`, `terminer(...)`) et des problèmes de branches divergentes. L'amélioration mise en place est de partir de la dernière version de `main` et de vérifier les contrats communs avant les fusions. **[Confirmer que cela correspond à votre rétrospective réelle.]**

### Itération 2 — Gestion complète, persistance et robustesse

**Objectif planifié :** compléter les modifications de tâches, la sauvegarde, le rechargement et la gestion des erreurs.

**Récits sélectionnés :** US03, US05, US07, US08, US09, US11, US12, US13 et US14.

**Travaux :** intégration du `FileManager`, chargement dans `Main`, gestion des identifiants après rechargement, complétion du menu, scénarios d'erreur et documentation.

**Version obtenue et vérifications réellement réalisées :** **[À compléter : indiquer commit, captures et scénarios effectués, pas seulement les intentions]**.

**Rétrospective / décisions :** **[À compléter avec la discussion réelle de l'équipe et une amélioration concrète adoptée]**.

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

# Mini-projet 2 — Préparation du filet de sécurité

- Objectif : disposer de références reproductibles avant les refactorings.
- Travail réalisé : tag v1.0.0, branche test/filet-securite, huit scénarios, sorties de référence, fichier de données fictives produit par v1.0.0 et script Bash de rejeu isolé.
- Résultat observé le 25 novembre 2026 : 8 scénarios réussis, 0 échec.
- Responsable de la préparation : A ; les autres membres pourront rejouer les scénarios sur leurs branches.
- Issue et PR : ajouter les liens réels après création/fusion ; ne pas inventer de numéros.
- Décision d'équipe proposée : rejouer les huit scénarios après chaque petit pas et avant chaque PR de refactoring ; séparer les corrections fonctionnelles des refactorings.

## Mini-projet 2 — Maintenance, évolution et distribution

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
