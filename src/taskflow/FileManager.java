package taskflow;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

public class FileManager {

    private final Path chemin;

    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(
            chemin,
            "Le chemin du fichier est obligatoire."
        );
    }

    public void sauvegarder(List<Task> taches) throws IOException {
        Properties props = new Properties();

        props.setProperty("task.count", String.valueOf(taches.size()));

        for (int i = 0; i < taches.size(); i++) {
            Task t = taches.get(i);
            String prefixe = "task." + (i + 1) + ".";

            props.setProperty(prefixe + "id", String.valueOf(t.getId()));
            props.setProperty(prefixe + "titre", t.getTitre());
            props.setProperty(prefixe + "priorite", t.getPriorite().name());
            
            String echeanceStr = (t.getEcheance() != null) ? t.getEcheance().toString() : "";
            props.setProperty(prefixe + "echeance", echeanceStr);

            // Utilisation de t.getStatus().name() au lieu de t.getStatut()
            props.setProperty(prefixe + "statut", t.getStatus().name());
        }

        if (chemin.getParent() != null) {
            Files.createDirectories(chemin.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(chemin, StandardCharsets.UTF_8)) {
            props.store(writer, "Fichier de donnees TaskFlow");
        }
    }

    public List<Task> charger() throws IOException {
        List<Task> taches = new ArrayList<>();

        if (!Files.exists(chemin)) {
            return taches;
        }

        Properties props = new Properties();

        try (BufferedReader reader = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (Exception e) {
            throw new IOException("Erreur lors de la lecture du fichier de données : " + e.getMessage(), e);
        }

        String countStr = props.getProperty("task.count");
        if (countStr == null) {
            throw new IOException("Fichier corrompu ou mal formé : clé 'task.count' manquante.");
        }

        try {
            int count = Integer.parseInt(countStr.trim());

            for (int i = 1; i <= count; i++) {
                String prefixe = "task." + i + ".";

                String idStr = props.getProperty(prefixe + "id");
                String titre = props.getProperty(prefixe + "titre");
                String prioriteStr = props.getProperty(prefixe + "priorite");
                String echeanceStr = props.getProperty(prefixe + "echeance");
                String statutStr = props.getProperty(prefixe + "statut");

                if (idStr == null || titre == null || prioriteStr == null || statutStr == null) {
                    throw new IOException("Données manquantes pour la tâche " + i);
                }

                int id = Integer.parseInt(idStr.trim());
                Priorite priorite = Priorite.valueOf(prioriteStr.trim());
                // Utilisation de Status (avec S) au lieu de Statut
                Status statut = Status.valueOf(statutStr.trim());

                LocalDate echeance = null;
                if (echeanceStr != null && !echeanceStr.trim().isEmpty()) {
                    echeance = LocalDate.parse(echeanceStr.trim());
                }

                Task task = new Task(id, titre, priorite, echeance, statut);
                taches.add(task);
            }
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IOException("Fichier de données mal formé ou contient des valeurs invalides.", e);
        }

        return taches;
    }
}