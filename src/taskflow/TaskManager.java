
package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
        throw new UnsupportedOperationException(
            "Afficher les tâches: non implémenté");
    }

    // US04 - Terminer une tâche
    public void terminerTache(int id) {
        throw new UnsupportedOperationException(
            "Terminer une tâche: non implémenté");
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
    for (Task t : taches) {
        if (t.getId() == id) {
            t.setEcheance(null);
            return;
        }
    }
    throw new IllegalArgumentException("Tâche introuvable : " + id);
}

    // US13 - Charger les tâches en mémoire
    public void chargerTaches(List<Task> tachesChargees) {
        throw new UnsupportedOperationException(
            "Charger les tâches : non implémenté");
    }
}
