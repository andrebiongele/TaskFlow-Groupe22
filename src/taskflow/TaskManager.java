
package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {

    // Liste des taches en mémoire
    private final List<Task> taches = new ArrayList<>();

    // Prochain identifiant à attribuer
    private int prochainId = 1;
    // Méthode utilitaire : retrouve une tâche par son id
private Task trouverTache(int id) {
    for (Task t : taches) {
        if (t.getId() == id) {
            return t;
        }
    }
    throw new IllegalArgumentException("Aucune tâche avec l'identifiant " + id);
}

    // US01 - Ajouter une tache
    public Task ajouterTache(
            String titre,
            Priorite priorite,
            LocalDate echeance) {
        throw new UnsupportedOperationException(
            "Ajouter une tâche: non implémenté");
    }

    // US02 - Afficher les tâches
    public List<Task> obtenirToutesLesTaches() {
        return List.copyOf(taches);
    }

    // US04 - Terminer une tâche
    public void terminerTache(int id) {
        Task t = trouverTache(id);
        t.terminer(t.getStatus());
    }

    // US05 - Modifier la priorité
    public void modifierPriorite(int id, Priorite priorite) {
        Task t = trouverTache(id);
        t.setPriorite(priorite);
    }

    // US06 et US07 - Définir ou modifier l'échéance
    public void definirEcheance(int id, LocalDate echeance) {
        throw new UnsupportedOperationException(
            "Définir l'échéance: non implémenté");
    }

    // US08 - Retirer une échéance
    public void retirerEcheance(int id) {
        throw new UnsupportedOperationException(
            "Retirer l'échéance : non implémenté");
    }

    // US13 - Charger les tâches en mémoire
    public void chargerTaches(List<Task> tachesChargees) {
        throw new UnsupportedOperationException(
            "Charger les tâches : non implémenté");
    }
}
