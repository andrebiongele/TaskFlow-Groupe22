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

    // Constructeur officiel de l'équipe
    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(
            chemin,
            "Le chemin du fichier est obligatoire."
        );
    }

    /**
     * US14 - Sauvegarder la liste des tâches dans le fichier local
     */
    public void sauvegarder(List<Task> taches) throws IOException {
        Properties props = new Properties();

        // 1. Enregistrer le nombre total de tâches
        props.setProperty("task.count", String.valueOf(taches.size()));

        // 2. Parcourir chaque tâche et enregistrer ses attributs
        for (int i = 0; i < taches.size(); i++) {
            Task t = taches.get(i);
            String prefixe = "task." + (i + 1) + ".";

            props.setProperty(prefixe + "id", String.valueOf(t.getId()));
            props.setProperty(prefixe + "titre", t.getTitre());
            props.setProperty(prefixe + "priorite", t.getPriorite().name());
            
            String echeanceStr = (t.getEcheance() != null) ? t.getEcheance().toString() : "";
            props.setProperty(prefixe + "echeance", echeanceStr);

            props.setProperty(prefixe + "statut", t.getStatut().name());
        }

        // 3. S'assurer que le dossier parent existe
        if (chemin.getParent() != null) {
            Files.createDirectories(chemin.getParent());
        }

        // 4. Écrire le fichier au format UTF-8
        try (BufferedWriter writer = Files.newBufferedWriter(chemin, StandardCharsets.UTF_8)) {
            props.store(writer, "Fichier de donnees TaskFlow");
        }
    }

    /**
     * US12 - Charger les tâches au démarrage (Démarrage propre)
     */
    public List<Task> charger() throws IOException {
        List<Task> taches = new ArrayList<>();

        // Si le fichier n'existe pas, démarrer avec une liste vide
        if (!Files.exists(chemin)) {
            return taches;
        }

        Properties props = new Properties();

        // Lecture UTF-8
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
                Statut statut = Statut.valueOf(statutStr.trim());

                LocalDate echeance = null;
                if (echeanceStr != null && !echeanceStr.trim().isEmpty()) {
                    echeance = LocalDate.parse(echeanceStr.trim());
                }

                Task task = new Task(id, titre, priorite, echeance, statut);
                taches.add(task);
            }
        } catch (NumberFormatException | DateTimeParseException | IllegalArgumentException e) {
            throw new IOException("Fichier de données mal formé ou contient des valeurs invalides.", e);
        }

        return taches;
    }
}