package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskManager {

    // Liste des taches en mémoire
    private final List<Task> taches = new ArrayList<>();

    // Prochain identifiant à attribuer
    private int prochainId = 1;

    // US01 - Ajouter une tache
    public Task ajouterTache(
            String titre,
            Priorite priorite,
            LocalDate echeance) {

        // 1. Creer la nouvelle tâche

        Task nouvelleTache = new Task(
                prochainId,
                titre,
                priorite,
                echeance
        );

        // 2. Ajouter la tâche à la liste
        taches.add(nouvelleTache);

        // 3. Préparer le prochain identifiant
        prochainId++;

        // 4. Retourner la tâche créée
        return nouvelleTache;

    }

    // US02 - Afficher les tâches
    public List<Task> obtenirToutesLesTaches() {
        return taches;
    }

    // US04 - Terminer une tâche
    public void terminerTache(int id) throws IllegalArgumentException, IllegalStateException {
        Optional<Task> optTask = taches.stream()
                .filter(t -> t.getId() == id)
                .findFirst();

        if (optTask.isEmpty()) {
            throw new IllegalArgumentException("Erreur : Aucun identifiant correspondant à " + id + " n'a été trouvé.");
        }

        Task task = optTask.get();
        if (task.getStatus() == Status.TERMINEE) {
            throw new IllegalStateException("Erreur : La tâche #" + id + " est déjà marquée comme terminée.");
        }

        task.terminer();
    }

    // US05 - Modifier la priorité
    public void modifierPriorite(int id, Priorite priorite) {
        throw new UnsupportedOperationException(
                "Modifier la priorité: non implémenté");
    }

    // US06 et US07 - Définir ou modifier l'échéance
    public void definirEcheance(int id, LocalDate echeance) {
        if (echeance == null) {
            throw new IllegalArgumentException(
                    "Erreur : une échéance est obligatoire.");
        }

        for (Task t : taches) {
            if (t.getId() == id) {
                t.setEcheance(echeance);
                return;
            }
        }

        throw new IllegalArgumentException(
                "Erreur : aucune tâche trouvée avec l'identifiant " + id);
    }

    // US08 - Retirer une échéance
    public void retirerEcheance(int id) {
<<<<<<< HEAD
    for (Task t : taches) {
        if (t.getId() == id) {
            t.setEcheance(null);
            return;
        }
=======
        throw new UnsupportedOperationException(
                "Retirer l'échéance : non implémenté");
>>>>>>> origin/main
    }
    throw new IllegalArgumentException("Tâche introuvable : " + id);
}

    // US13 - Charger les tâches en mémoire
    public void chargerTaches(List<Task> tachesChargees) {

        if (tachesChargees == null) {
            throw new IllegalArgumentException(
                "La liste de tâches ne peut pas être nulle."
            );
        }

        int nouvelId = tachesChargees.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;

        this.taches.clear();
        this.taches.addAll(tachesChargees);
        this.prochainId = nouvelId;
    }
}