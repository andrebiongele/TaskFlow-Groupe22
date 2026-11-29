package taskflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

public class TaskPropertiesCodec {

    private static final String CLE_NOMBRE_TACHES = "task.count";
    private static final String PREFIXE_TACHE = "task.";
    private static final String CLE_ID = "id";
    private static final String CLE_TITRE = "titre";
    private static final String CLE_PRIORITE = "priorite";
    private static final String CLE_ECHEANCE = "echeance";
    private static final String CLE_STATUT = "statut";

    private static final long NOMBRE_CHAMPS_PAR_TACHE = 5L;

    public Properties encoder(List<Task> taches) {

        Properties props = new Properties();

        props.setProperty(CLE_NOMBRE_TACHES,
                Integer.toString(taches.size()));

        for (int i = 0; i < taches.size(); i++) {

            Task t = Objects.requireNonNull(
                    taches.get(i),
                    "Tâche nulle");

            String prefixe = PREFIXE_TACHE + (i + 1) + ".";

            props.setProperty(prefixe + CLE_ID,
                    Integer.toString(t.getId()));

            props.setProperty(prefixe + CLE_TITRE,
                    t.getTitre());

            props.setProperty(prefixe + CLE_PRIORITE,
                    t.getPriorite().name());

            props.setProperty(prefixe + CLE_ECHEANCE,
                    t.getEcheance() == null
                            ? ""
                            : t.getEcheance().toString());

            props.setProperty(prefixe + CLE_STATUT,
                    t.getStatus().name());
        }

        return props;
    }

    public List<Task> decoder(Properties props) {

        List<Task> taches = new ArrayList<>();
        Set<Integer> identifiants = new HashSet<>();

        String nombre = champObligatoire(
                props,
                CLE_NOMBRE_TACHES);

        int count = Integer.parseInt(nombre.trim());

        if (count < 0) {
            throw new IllegalArgumentException(
                    "task.count négatif");
        }

        // Chaque tâche contient exactement cinq propriétés.
        if (props.size()
                != 1L + NOMBRE_CHAMPS_PAR_TACHE * count) {
            throw new IllegalArgumentException(
                    "Nombre de propriétés incohérent avec task.count");
        }

        for (int i = 1; i <= count; i++) {

            String prefixe = PREFIXE_TACHE + i + ".";

            int id = Integer.parseInt(
                    champObligatoire(
                            props,
                            prefixe + CLE_ID).trim());

            String titre = champObligatoire(
                    props,
                    prefixe + CLE_TITRE);

            Priorite priorite =
                    Priorite.valueOf(
                            champObligatoire(
                                    props,
                                    prefixe + CLE_PRIORITE).trim());

            String dateTexte =
                    champObligatoire(
                            props,
                            prefixe + CLE_ECHEANCE);

            Status status =
                    Status.valueOf(
                            champObligatoire(
                                    props,
                                    prefixe + CLE_STATUT).trim());

            if (id <= 0 || !identifiants.add(id)) {
                throw new IllegalArgumentException(
                        "Identifiant invalide ou dupliqué : " + id);
            }

            if (titre.isBlank()) {
                throw new IllegalArgumentException(
                        "Titre vide : tâche " + id);
            }

            LocalDate echeance =
                    dateTexte.isBlank()
                            ? null
                            : LocalDate.parse(dateTexte.trim());

            taches.add(
                    new Task(
                            id,
                            titre,
                            priorite,
                            echeance,
                            status));
        }

        return taches;
    }

    
    private static String champObligatoire(
            Properties props,
            String cle) {

        String valeur = props.getProperty(cle);

        if (valeur == null) {
            throw new IllegalArgumentException(
                    "Clé manquante : " + cle);
        }

        return valeur;
    }
}