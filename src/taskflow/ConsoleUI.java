
package taskflow;

import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final TaskManager taskManager;

    // Constructeur
    public ConsoleUI(TaskManager taskManager) {
        this.taskManager = taskManager;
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
}
