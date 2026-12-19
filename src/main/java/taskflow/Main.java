package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;

public class Main {

    private static final Logger LOGGER =
        LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        LOGGER.info("Demarrage de TaskFlow");

        // B2 - Chargement de la configuration
        Configuration configuration;

        try {
            configuration = Configuration.charger(
                System.getenv(),
                System.getProperties()
            );

                } catch (IllegalArgumentException | IllegalStateException e) {

            LOGGER.error("Configuration invalide. Arret de TaskFlow.");

            System.err.println(
                "Erreur de configuration : " + e.getMessage()
            );

            System.exit(1);
            return;
        }
        TaskManager taskManager = new TaskManager();

        FileManager fileManager = new FileManager(
            configuration.getCheminDonnees()
        );

        // US13 - Charger les tâches au démarrage
        try {
            List<Task> tachesChargees = fileManager.charger();

            taskManager.chargerTaches(tachesChargees);
            LOGGER.info("{} tache(s) chargee(s) avec succes",
                    tachesChargees.size());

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

        // B2 - Transmettre la configuration à la console
        ConsoleUI consoleUI = new ConsoleUI(
            taskManager,
            fileManager,
            configuration
        );

        consoleUI.demarrer();
        LOGGER.info("Arret normal de TaskFlow");
    }
}