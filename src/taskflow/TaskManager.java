package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskManager {

    private final List<Task> taches = new ArrayList<>();
    private int prochainId = 1;

    public Task ajouterTache(
            String titre,
            Priorite priorite,
            LocalDate echeance) {
    
        Task nouvelleTache = new Task(
            prochainId,
            titre,
            priorite,
            echeance
        );

        taches.add(nouvelleTache);
        prochainId++;
        return nouvelleTache;
    }

    public List<Task> obtenirToutesLesTaches() {
        return taches;
    }

    public void terminerTache(int id) throws IllegalArgumentException, IllegalStateException {
        Optional<Task> optTask = taches.stream()
                .filter(t -> t.getId() == id)
                .findFirst();

        if (optTask.isEmpty()) {
            throw new IllegalArgumentException("Erreur : Aucun identifiant correspondant à " + id + " n'a été trouvé.");
        }

        Task task = optTask.get();
        // Utilisation de Status (avec S) et getStatus()
        if (task.getStatus() == Status.TERMINEE) { 
            throw new IllegalStateException("Erreur : La tâche #" + id + " est déjà marquée comme terminée.");
        }

        task.terminer();
    }

    public void modifierPriorite(int id, Priorite priorite) {
        throw new UnsupportedOperationException(
            "Modifier la priorité: non implémenté");
    }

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

    public void retirerEcheance(int id) {
        throw new UnsupportedOperationException(
            "Retirer l'échéance : non implémenté");
    }

    public void chargerTaches(List<Task> tachesChargees) {
        this.taches.clear();
        if (tachesChargees != null) {
            this.taches.addAll(tachesChargees);
            this.prochainId = tachesChargees.stream()
                    .mapToInt(Task::getId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}