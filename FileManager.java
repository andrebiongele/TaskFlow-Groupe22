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