package taskflow;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskManager {

    private static final Logger LOGGER =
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

        LOGGER.warn("Identifiant de tache inconnu : {}", id);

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

        if (t.getStatus() == Status.TERMINEE) {
            LOGGER.warn(
                "Tentative de terminer une tache deja terminee : {}",
                id
            );
        }

        // La classe Task reste responsable du changement
        // de statut et de la validation.
        t.terminer();
    }

    // ==========================================
    // US05 - MODIFIER LA PRIORITÉ (B)
    // ==========================================

    public void modifierPriorite(int id, Priorite priorite) {

        if (priorite == null) {

            LOGGER.warn(
                "Tentative de definir une priorite nulle : {}",
                id
            );

            throw new IllegalArgumentException(
                "Erreur : la priorité ne peut pas être nulle."
            );
        }

        Task t = trouverTache(id);

        t.setPriorite(priorite);
    }

    // ==========================================
    // US06 ET US07 - DÉFINIR OU MODIFIER
    // UNE ÉCHÉANCE (D)
    // ==========================================

    public void definirEcheance(int id, LocalDate echeance) {

        if (echeance == null) {

            LOGGER.warn(
                "Tentative de definir une echeance nulle : {}",
                id
            );

            throw new IllegalArgumentException(
                "Erreur : une échéance est obligatoire."
            );
        }

        Task t = trouverTache(id);

        t.setEcheance(echeance);
    }

    // ==========================================
    // US08 - RETIRER UNE ÉCHÉANCE (D)
    // ==========================================

    public void retirerEcheance(int id) {

        Task t = trouverTache(id);

        // null représente l'absence d'échéance
        t.setEcheance(null);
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
    }
}