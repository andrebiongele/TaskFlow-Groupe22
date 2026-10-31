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
Tableau GitHub Projects : **[Coller ici l'URL exacte]**.  
Les **priorités, estimations et états définitifs** doivent être reportés depuis les Issues/Projects, qui font foi.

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

**Exemples de traces déjà discutées :** [PR #21](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/21) (travail de B), [PR #22](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/22) (travail de D), [PR #20](https://github.com/andrebiongele/TaskFlow-Groupe22/pull/20) (ancienne contribution de C). **Vérifier leur statut et renseigner les PR finales**, notamment celles de A et les nouvelles PR de C/D; une ancienne PR ne prouve pas qu'un récit est terminé.

## 7. Décisions techniques et ajustements documentés

- Application **console Java 21**, sans interface graphique ou base de données.
- Conventions retenues : `Status`, `getStatus()` et `Task.terminer()` sans paramètre.
- Persistance locale : Java `Properties` en UTF-8, chemin `data/tasks.properties`.
- Sauvegarde **explicite** via le menu; rechargement automatique au démarrage.
- Protection de la liste interne par `List.copyOf(...)` lors de la consultation.
- Contrats communs documentés dans [`architecture.md`](architecture.md).
- Les conflits Git sont résolus sans supprimer les fonctionnalités fusionnées par d'autres membres, avec compilation et tests après résolution.

## 8. Éléments à finaliser avant remise

- Remplacer les noms génériques A/B/C/D par les vrais membres de l'équipe.
- Ajouter le lien du tableau GitHub Projects et corriger les états/estimations selon la réalité.
- Indiquer pour chaque itération le résultat livré, les tests, la revue et la rétrospective réellement tenues.
- Ajouter les liens des PR et revues de code **de chaque membre**; vérifier au moins deux récits principalement développés, une PR de code et une revue effectuée par membre.
- Vérifier l'accès du professeur et du correcteur au dépôt et au tableau.
