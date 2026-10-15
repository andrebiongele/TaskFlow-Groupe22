package taskflow;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskManager {
    private final List<Task> taches = new ArrayList<>();

    public List<Task> obtenirToutesLesTaches() {
        return taches;
    }

    /**
     * US03 - Gérer les erreurs de statut
     */
    public void marquerCommeTerminee(int id) throws IllegalArgumentException, IllegalStateException {
        // 1. Vérification : L'identifiant existe-t-il ?
        Optional<Task> optTask = taches.stream()
                .filter(t -> t.getId() == id)
                .findFirst();

        if (optTask.isEmpty()) {
            throw new IllegalArgumentException("Erreur : Aucun identifiant correspondant à " + id + " n'a été trouvé.");
        }

        Task task = optTask.get();

        // 2. Vérification : La tâche est-elle déjà terminée ?
        if (task.getStatut() == Statut.TERMINE) { // Assure-toi de la valeur dans ton enum Statut (ex: TERMINE ou COMPLETED)
            throw new IllegalStateException("Erreur : La tâche #" + id + " (" + task.getTitre() + ") est déjà marquée comme terminée.");
        }

        // Si tout est valide, on met à jour le statut
        task.setStatut(Statut.TERMINE);
    }
}