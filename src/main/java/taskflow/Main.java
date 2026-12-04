package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger LOGGER =
        LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {

        LOGGER.info("Demarrage de TaskFlow");

        TaskManager taskManager = new TaskManager();

        FileManager fileManager = new FileManager(
            Path.of("data/tasks.properties")
        );

        // US13 - Charger les tâches au démarrage
        try {
            List<Task> tachesChargees = fileManager.charger();

            taskManager.chargerTaches(tachesChargees);
            LOGGER.info("{} tache(s) chargee(s) avec succes",
                    tachesChargees.size());

            LOGGER.info("{} tâche(s) chargée(s)", tachesChargees.size());

            System.out.println(
                tachesChargees.size()
                + " tâche(s) chargée(s) avec succès."
            );

        } catch (IOException | IllegalArgumentException e) {

            LOGGER.error("Echec du chargement initial des taches", e);

            System.err.println(
                "Erreur au démarrage : " + e.getMessage()
            );

            // Ne pas démarrer si les données sont invalides
            LOGGER.info("Arret de TaskFlow apres echec du demarrage");
            return;
        }

        // Initialiser la console avec la sauvegarde
        ConsoleUI consoleUI = new ConsoleUI(
            taskManager,
            fileManager
        );

        consoleUI.demarrer();
        LOGGER.info("Arret normal de TaskFlow");
    }
}