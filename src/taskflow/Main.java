package taskflow;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        TaskManager taskManager = new TaskManager();

        FileManager fileManager = new FileManager(
            Path.of("data/tasks.properties")
        );

        // US13 - Charger les tâches au démarrage
        try {
            List<Task> tachesChargees = fileManager.charger();

            taskManager.chargerTaches(tachesChargees);

            System.out.println(
                tachesChargees.size()
                + " tâche(s) chargée(s) avec succès."
            );

        } catch (IOException | IllegalArgumentException e) {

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
