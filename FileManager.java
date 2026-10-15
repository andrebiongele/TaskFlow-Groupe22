package taskflow;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

public class FileManager {
    private final Path cheminFichier;

    // Constructeur conforme à l'architecture : FileManager(Path chemin)
    public FileManager(Path cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    /**
     * US14 - Sauvegarder la liste des tâches dans le fichier local
     */
    public void sauvegarder(List<Task> taches) throws IOException {
        Properties props = new Properties();

        // 1. Sauvegarder le nombre total de tâches
        props.setProperty("task.count", String.valueOf(taches.size()));

        // 2. Parcourir chaque tâche et enregistrer ses attributs
        for (int i = 0; i < taches.size(); i++) {
            Task t = taches.get(i);
            String prefixe = "task." + (i + 1) + ".";

            props.setProperty(prefixe + "id", String.valueOf(t.getId()));
            props.setProperty(prefixe + "titre", t.getTitre());
            props.setProperty(prefixe + "priorite", t.getPriorite().name());
            
            // Échéance : chaîne vide si aucune date
            String echeanceStr = (t.getEcheance() != null) ? t.getEcheance().toString() : "";
            props.setProperty(prefixe + "echeance", echeanceStr);

            props.setProperty(prefixe + "statut", t.getStatut().name());
        }

        // 3. S'assurer que le dossier parent (data/) existe
        if (cheminFichier.getParent() != null) {
            Files.createDirectories(cheminFichier.getParent());
        }

        // 4. Écrire le fichier au format UTF-8
        try (BufferedWriter writer = Files.newBufferedWriter(cheminFichier, StandardCharsets.UTF_8)) {
            props.store(writer, "Fichier de donnees TaskFlow");
        }
    }
}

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
import java.util.Properties;

public class FileManager {
    private final Path cheminFichier;

    public FileManager(Path cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    /**
     * US14 - Sauvegarder la liste des tâches
     */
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

            props.setProperty(prefixe + "statut", t.getStatut().name());
        }

        if (cheminFichier.getParent() != null) {
            Files.createDirectories(cheminFichier.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(cheminFichier, StandardCharsets.UTF_8)) {
            props.store(writer, "Fichier de donnees TaskFlow");
        }
    }

    /**
     * US12 - Charger les tâches au démarrage (Démarrage propre)
     */
    public List<Task> charger() throws IOException {
        List<Task> taches = new ArrayList<>();

        // Règle 2 : Si le fichier n'existe pas, démarrer avec une liste vide
        if (!Files.exists(cheminFichier)) {
            return taches;
        }

        Properties props = new Properties();

        // Règle 3 : Lecture UTF-8 et gestion des erreurs de fichier illisible
        try (BufferedReader reader = Files.newBufferedReader(cheminFichier, StandardCharsets.UTF_8)) {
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

                // Reconstruction de la tâche restaurée
                Task task = new Task(id, titre, priorite, echeance, statut);
                taches.add(task);
            }
        } catch (NumberFormatException | DateTimeParseException | IllegalArgumentException e) {
            throw new IOException("Fichier de données mal formé ou contient des valeurs invalides.", e);
        }

        return taches;
    }
}