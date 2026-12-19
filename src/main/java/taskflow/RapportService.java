package taskflow;

import java.time.LocalDate;
import java.util.List;

public final class RapportService {

    public String genererResume(
            List<Task> taches,
            LocalDate dateReference) {

        if (taches == null) {
            throw new IllegalArgumentException(
                    "La liste des tâches ne peut pas être nulle");
        }

        if (dateReference == null) {
            throw new IllegalArgumentException(
                    "La date de référence ne peut pas être nulle");
        }

        int aFaire = 0;
        int terminees = 0;
        int enRetard = 0;

        for (Task tache : taches) {

            if (tache.getStatus() == Status.A_FAIRE) {
                aFaire++;
            }

            if (tache.getStatus() == Status.TERMINEE) {
                terminees++;
            }

            if (tache.estEnRetard(dateReference)) {
                enRetard++;
            }
        }

        return "Nombre de tâches à faire : " + aFaire
                + "\nNombre de tâches terminées : " + terminees
                + "\nNombre de tâches en retard : " + enRetard;
    }
}