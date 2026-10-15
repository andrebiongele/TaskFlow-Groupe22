package taskflow;

import java.io.IOException;

public class ConsoleUI {
    private final TaskManager taskManager;
    private final FileManager fileManager;

    public ConsoleUI(TaskManager taskManager, FileManager fileManager) {
        this.taskManager = taskManager;
        this.fileManager = fileManager;
    }

    /**
     * US09 - Capturer les erreurs d'écriture lors de la sauvegarde
     */
    public void sauvegarderTaches() {
        try {
            fileManager.sauvegarder(taskManager.obtenirToutesLesTaches());
            System.out.println("Sauvegarde effectuée avec succès.");
        } catch (IOException e) {
            // US 09 : On attrape l'erreur d'écriture et on informe clairement l'utilisateur
            System.out.println("Erreur : Impossible de sauvegarder les tâches. " + e.getMessage());
        }
    }
}

public void completerTache(int id) {
    try {
        taskManager.marquerCommeTerminee(id);
        System.out.println("Tâche #" + id + " marquée comme terminée avec succès.");
    } catch (IllegalArgumentException | IllegalStateException e) {
        // US 03 : Message d'alerte explicite
        System.out.println(e.getMessage());
    }
}