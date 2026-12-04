package taskflow;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        LOG.info("Démarrage de l'application TaskFlow");

        TaskManager taskManager = new TaskManager();

        FileManager fileManager = new FileManager(
            Path.of("data/tasks.properties")
        );

        // US13 - Charger les tâches au démarrage
        try {
            List<Task> tachesChargees = fileManager.charger();

            taskManager.chargerTaches(tachesChargees);

            LOG.info("{} tâche(s) chargée(s)", tachesChargees.size());

            System.out.println(
                tachesChargees.size()
                + " tâche(s) chargée(s) avec succès."
            );

        } catch (IOException | IllegalArgumentException e) {

            LOG.error("Fichier de données illisible ou mal formé au démarrage", e);

            System.err.println(
                "Erreur au démarrage : " + e.getMessage()
            );

            // Ne pas démarrer si les données sont invalides
            return;
        }

        // Initialiser la console avec la sauvegarde
        ConsoleUI consoleUI = new ConsoleUI(
            taskManager,
            fileManager
        );

        consoleUI.demarrer();
    }
}