package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskManager {

    private static final Logger LOG = 
        LoggerFactory.getLogger(TaskManager.class);

    // Liste des tâches en mémoire
    private final List<Task> taches = new ArrayList<>();

    // Prochain identifiant à attribuer
    private int prochainId = 1;

    // ==========================================
    // MÉTHODE UTILITAIRE
    // ==========================================

    private Task trouverTache(int id) {

        for (Task t : taches) {
            if (t.getId() == id) {
                return t;
            }
        }

        LOG.warn("Unknown task id {}", id);
        throw new IllegalArgumentException(
            "Aucune tâche avec l'identifiant " + id
        );
    }

    // ==========================================
    // US01 - AJOUTER UNE TÂCHE (A)
    // ==========================================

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

        LOG.info("Task {} created", nouvelleTache.getId());

        prochainId++;

        return nouvelleTache;
    }

    // ==========================================
    // US02 - AFFICHER LES TÂCHES (B)
    // ==========================================

    public List<Task> obtenirToutesLesTaches() {

        // Empêche la modification directe de la liste
        return List.copyOf(taches);
    }

    // ==========================================
    // US04 - TERMINER UNE TÂCHE (B)
    // ==========================================

    public void terminerTache(int id) {

        Task t = trouverTache(id);

        // La classe Task gère le changement de statut
        // et le cas où la tâche est déjà terminée.
        t.terminer();

        LOG.info("Task {} completed", id);
    }

    // ==========================================
    // US05 - MODIFIER LA PRIORITÉ (B)
    // ==========================================

    public void modifierPriorite(int id, Priorite priorite) {

        if (priorite == null) {
            throw new IllegalArgumentException(
                "Erreur : la priorité ne peut pas être nulle."
            );
        }

        Task t = trouverTache(id);

        t.setPriorite(priorite);

        LOG.info("Priority changed for task {}", id);
    }

    // ==========================================
    // US06 ET US07 - DÉFINIR OU MODIFIER
    // UNE ÉCHÉANCE (D)
    // ==========================================

    public void definirEcheance(int id, LocalDate echeance) {

        if (echeance == null) {
            throw new IllegalArgumentException(
                "Erreur : une échéance est obligatoire."
            );
        }

        Task t = trouverTache(id);

        t.setEcheance(echeance);
        LOG.info("Due date updated for task {}", id);
    }

    // ==========================================
    // US08 - RETIRER UNE ÉCHÉANCE (D)
    // ==========================================

    public void retirerEcheance(int id) {

        Task t = trouverTache(id);

        // null représente l'absence d'échéance
        t.setEcheance(null);
        LOG.info("Due date removed for task {}", id);
    }

    // ==========================================
    // US13 - CHARGER LES TÂCHES EN MÉMOIRE (A)
    // ==========================================

    public void chargerTaches(List<Task> tachesChargees) {

        if (tachesChargees == null) {
            throw new IllegalArgumentException(
                "La liste de tâches ne peut pas être nulle."
            );
        }

        // Calculer le prochain ID disponible
     int prochainIdDisponible = tachesChargees.stream()
         .mapToInt(Task::getId)
         .max()
         .orElse(0) + 1;

     // Restaurer les tâches
     this.taches.clear();
     this.taches.addAll(tachesChargees);

     // Mettre à jour le prochain identifiant
     this.prochainId = prochainIdDisponible;

    LOG.info("Loaded {} tasks into memory", tachesChargees.size());
    }
}