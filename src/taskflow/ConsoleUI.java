package taskflow;

import java.io.IOException;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final TaskManager taskManager;
    private final FileManager fileManager;

    
    public ConsoleUI(TaskManager taskManager, FileManager fileManager) {
        this.taskManager = taskManager;
        this.fileManager = fileManager;
        this.scanner = new Scanner(System.in);
    }

    // Démarrer l'interface console
    public void demarrer() {
        throw new UnsupportedOperationException(
            "Menu principal non implémenté");
    }

    // Afficher le menu
    private void afficherMenu() {
        throw new UnsupportedOperationException(
            "Afficher le menu : non implémenté");
    }

    // Récupérer le choix utilisateur
    private int demanderChoix() {
        throw new UnsupportedOperationException(
            "Saisie du choix : non implémentée");
    }

    // Demander les informations d'une nouvelle tâche
    private void demanderInformationsTache() {
        throw new UnsupportedOperationException(
            "Saisie d'une tâche : non implémentée");
    }

    // Afficher la liste des tâches
    private void afficherTaches() {
        throw new UnsupportedOperationException(
            "Affichage des tâches : non implémenté");
    }

    // Afficher un message
    private void afficherMessage(String message) {
        System.out.println(message);
    }

    // ==========================================
    // MÉTHODES AJOUTÉES (US 09 et US 03)
    // ==========================================

    /**
     * US09 - Capturer les erreurs d'écriture lors de la sauvegarde
     */
    public void sauvegarderTaches() {
        try {
            fileManager.sauvegarder(taskManager.obtenirToutesLesTaches());
            afficherMessage("Sauvegarde effectuée avec succès.");
        } catch (IOException e) {
            // US 09 : On attrape l'erreur d'écriture et on informe clairement l'utilisateur
            afficherMessage("Erreur : Impossible de sauvegarder les tâches. " + e.getMessage());
        }
    }

  /**
     * US03 - Gérer les erreurs de statut
     */
    public void completerTache(int id) {
        try {
            taskManager.terminerTache(id); // <--- Remplacé 'marquerCommeTerminee' par 'terminerTache'
            afficherMessage("Tâche #" + id + " marquée comme terminée avec succès.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            // US 03 : Message d'alerte explicite
            afficherMessage(e.getMessage());
        }
    }
}