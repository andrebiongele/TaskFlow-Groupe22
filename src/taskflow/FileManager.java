package taskflow;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

public class FileManager {
    
        // Format de persistance (compatible v1.0.0) : ne pas modifier ces valeurs.
    private static final String CLE_NOMBRE_TACHES = "task.count";
    private static final String PREFIXE_TACHE = "task.";
    private static final String SEPARATEUR_CLE = ".";

    private static final String CLE_ID = "id";
    private static final String CLE_TITRE = "titre";
    private static final String CLE_PRIORITE = "priorite";
    private static final String CLE_ECHEANCE = "echeance";
    private static final String CLE_STATUT = "statut";

    // Propriétés écrites par tâche (id, titre, priorité, échéance, statut)
    // et propriétés globales (task.count).
    private static final int PROPRIETES_PAR_TACHE = 5;
    private static final int PROPRIETES_GLOBALES = 1;

    private static final String COMMENTAIRE_FICHIER = "Donnees TaskFlow";
    

    private final Path chemin;

    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(chemin, "Chemin obligatoire");
    }

    // US14 : enregistrer les tâches dans un fichier .properties (UTF-8).
    public void sauvegarder(List<Task> taches) throws IOException {
        Objects.requireNonNull(taches, "Liste de tâches obligatoire");

        Properties props = new Properties();
        
        props.setProperty(CLE_NOMBRE_TACHES, Integer.toString(taches.size()));
       
        for (int i = 0; i < taches.size(); i++) {
            
            Task t = Objects.requireNonNull(taches.get(i), "Tâche nulle");
            String prefixe = PREFIXE_TACHE + (i + 1) + SEPARATEUR_CLE;
            props.setProperty(prefixe + CLE_ID, Integer.toString(t.getId()));
            props.setProperty(prefixe + CLE_TITRE, t.getTitre());
            props.setProperty(prefixe + CLE_PRIORITE, t.getPriorite().name());
            props.setProperty(prefixe + CLE_ECHEANCE,
                t.getEcheance() == null ? "" : t.getEcheance().toString());
            props.setProperty(prefixe + CLE_STATUT, t.getStatus().name());
            
        }

        // Fichier temporaire dans le même dossier pour ne pas tronquer
        // la sauvegarde précédente si l'écriture échoue.
        Path dossier = chemin.toAbsolutePath().getParent();
        Files.createDirectories(dossier);
        Path temporaire = Files.createTempFile(dossier, "taskflow-", ".tmp");

        try {
            try (Writer writer = Files.newBufferedWriter(
                    temporaire, StandardCharsets.UTF_8)) {
                        
                props.store(writer,  COMMENTAIRE_FICHIER);
            }

            try {
                Files.move(temporaire, chemin,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, chemin,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }
    }

    // US12 : fichier absent -> liste vide.
    // US03 : fichier illisible ou corrompu -> IOException, sans le modifier.
    public List<Task> charger() throws IOException {
        if (Files.notExists(chemin)) {
            return new ArrayList<>();
        }

        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(
                chemin, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IllegalArgumentException e) {
            throw new IOException("Fichier de données corrompu.", e);
        }

        List<Task> taches = new ArrayList<>();
        Set<Integer> identifiants = new HashSet<>();

        try {
            
            String nombre =champObligatoire(props, CLE_NOMBRE_TACHES);
           
            int count = Integer.parseInt(nombre.trim());

            if (count < 0) {
                throw new IllegalArgumentException("task.count négatif");
            }

            // Chaque tâche contient exactement PROPRIETES_PAR_TACHE propriétés.
            if (props.size() !=PROPRIETES_GLOBALES + (long) PROPRIETES_PAR_TACHE  * count) {
                throw new IllegalArgumentException(
                        "Nombre de propriétés incohérent avec task.count");
            }

            for (int i = 1; i <= count; i++) {
                
                String prefixe = PREFIXE_TACHE + i + SEPARATEUR_CLE;
                int id = Integer.parseInt(champObligatoire(props, prefixe + CLE_ID).trim());
                String titre = champObligatoire(props, prefixe + CLE_TITRE);
                Priorite priorite = Priorite.valueOf(champObligatoire(props, prefixe + CLE_PRIORITE).trim());
                String dateTexte = champObligatoire(props, prefixe + CLE_ECHEANCE);
                Status status = Status.valueOf(champObligatoire(props, prefixe + CLE_STATUT).trim());
                
                if (id <= 0 || !identifiants.add(id)) {
                    throw new IllegalArgumentException(
                            "Identifiant invalide ou dupliqué : " + id);
                }
                if (titre.isBlank()) {
                    throw new IllegalArgumentException("Titre vide : tâche " + id);
                }

                LocalDate echeance = dateTexte.isBlank()
                        ? null
                        : LocalDate.parse(dateTexte.trim());

                taches.add(new Task(id, titre, priorite, echeance, status));
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IOException("Fichier de données invalide : " + e.getMessage(), e);
        }

        return taches;
    }

    private static String champObligatoire(Properties props, String cle) {
        String valeur = props.getProperty(cle);
        if (valeur == null) {
            throw new IllegalArgumentException("Clé manquante : " + cle);
        }
        return valeur;
    }
}
