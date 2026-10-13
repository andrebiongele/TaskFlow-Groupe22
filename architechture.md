## 1. Classes principales

L'application TaskFlow est développée en Java et fonctionne exclusivement en console.

Elle repose sur cinq classes principales et deux énumérations.

| Classe | Responsabilité |
|---|---|
| Main | Point d'entrée de l'application. Initialise les composants et démarre le programme. |
| Task | Représente une tâche et ses informations. |
| TaskManager | Gère la création, la consultation et la modification des tâches. |
| ConsoleUI | Gère le menu, les saisies utilisateur et les affichages dans la console. |
| FileManager | Gère la sauvegarde et le rechargement des tâches dans un fichier local. |
| Priorite | Énumération des priorités autorisées. |
| Statut | Énumération des statuts autorisés. |

### Principes de conception

- Chaque classe possède une responsabilité clairement définie.
- ConsoleUI ne doit pas contenir la logique métier.
- TaskManager centralise les opérations sur les tâches.
- FileManager est responsable des opérations de lecture et d'écriture du fichier.
- Toutes les classes utilisent le même modèle Task.
- Les membres doivent respecter les contrats des méthodes convenus par l'équipe.

## 2. Modèle de données

Une tâche contient cinq attributs :

| Attribut | Type Java | Règle |
|---|---|---|
| id | int | Identifiant positif, unique et stable |
| titre | String | Obligatoire et non vide |
| priorite | Priorite | BASSE, NORMALE ou ELEVEE |
| echeance | LocalDate | Facultative, une valeur null signifie aucune échéance |
| statut | Statut | A_FAIRE ou TERMINEE |

### Règles métier

- L'identifiant est attribué automatiquement par TaskManager.
- Le titre ne peut pas être vide ou composé uniquement d'espaces.
- La priorité d'une nouvelle tâche est NORMALE par défaut.
- Le statut initial d'une nouvelle tâche est A_FAIRE.
- L'échéance est facultative.
- Une échéance doit correspondre à une date réelle au format AAAA-MM-JJ.
- Les dates passées sont autorisées.
- Après un rechargement, les identifiants doivent être conservés.
- Deux tâches peuvent avoir le même titre, mais pas le même identifiant.

## 3. Contrats des méthodes

### Classe Task

- `getId() : int` — Retourne l'identifiant.
- `getTitre() : String` — Retourne le titre.
- `getPriorite() : Priorite` — Retourne la priorité.
- `getEcheance() : LocalDate` — Retourne l'échéance ou `null`.
- `getStatut() : Statut` — Retourne le statut.
- `setPriorite(Priorite p) : void` — Modifie la priorité.
- `setEcheance(LocalDate d) : void` — Modifie l'échéance, ou la retire si `d` est `null`.
- `terminer() : void` — Marque la tâche comme terminée.

Le constructeur permet d'initialiser l'identifiant, le titre, la priorité, l'échéance et le statut. Il valide les données reçues.

### Classe TaskManager

- `ajouterTache(String titre, Priorite priorite, LocalDate echeance) : Task`
- `obtenirToutesLesTaches() : List<Task>`
- `terminerTache(int id) : void`
- `modifierPriorite(int id, Priorite priorite) : void`
- `definirEcheance(int id, LocalDate echeance) : void`
- `retirerEcheance(int id) : void`
- `chargerTaches(List<Task> taches) : void`

### Règles communes

- TaskManager attribue automatiquement les nouveaux identifiants.
- Une priorité `null` lors de l'ajout signifie la priorité par défaut `NORMALE`.
- Une échéance `null` représente l'absence d'échéance.
- Toute opération nécessitant un identifiant doit vérifier son existence.
- Une opération invalide ne doit pas modifier les données.
- Terminer une tâche déjà terminée doit être signalé.
- Le chargement doit préserver les identifiants et calculer correctement le prochain identifiant disponible.
- Les erreurs métier seront signalées par des exceptions Java adaptées, que ConsoleUI interceptera pour afficher des messages compréhensibles.
- La liste retournée par `obtenirToutesLesTaches()` ne doit pas permettre de modifier directement la collection interne de TaskManager.

## 4. Persistance des données

### Format choisi

L'application TaskFlow utilise un fichier local au format `.properties`, géré à l'aide de la classe standard Java `Properties`.

Emplacement du fichier : `data/tasks.properties`.

Chaque tâche est enregistrée avec les informations suivantes :

- Identifiant (`id`)
- Titre (`titre`)
- Priorité (`priorite`)
- Échéance (`echeance`)
- Statut (`statut`)

Le champ `task.count` indique le nombre de tâches enregistrées.

Une échéance absente est représentée par une valeur vide.

### Classe FileManager

**Constructeur :**
`FileManager(Path chemin)`

**Méthodes :**
- `sauvegarder(List<Task> taches) : void`
- `charger() : List<Task>`

Les opérations peuvent signaler une `IOException` en cas d'échec.

### Règles de sauvegarde

1. La sauvegarde est déclenchée explicitement par l'utilisateur.
2. Toutes les informations des tâches sont conservées.
3. Les données sont écrites en UTF-8.
4. Un message de réussite n'est affiché qu'après une sauvegarde réussie.
5. En cas d'erreur d'écriture, un message explicite est affiché.

### Règles de rechargement

1. Le rechargement est automatique au démarrage.
2. Si le fichier n'existe pas, l'application démarre avec une liste vide.
3. Si le fichier est illisible ou mal formé, l'application signale une erreur et interrompt le démarrage sans modifier le fichier.
4. Toutes les informations des tâches sont restaurées.
5. Les identifiants sont conservés après le rechargement.
6. Le prochain identifiant généré doit être distinct des identifiants déjà présents.

### Collaboration

C est responsable principal de la sauvegarde (US14).

A est responsable principal du rechargement (US13).

Les deux membres utilisent le même format de fichier et coordonnent leurs modifications de FileManager afin d'éviter les incompatibilités.
