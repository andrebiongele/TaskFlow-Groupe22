package taskflow;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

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


    public void demarrer() {

        while (true) {

            afficherMenu();

            int choix = demanderChoix();

            switch (choix) {

                case 1 -> demanderInformationsTache();

                case 0 -> {
                    System.out.println("Au revoir !");
                    return;
                }

                default -> System.out.println(
                    "Erreur : option invalide."
                );
            }
        }
    }

    private void afficherMenu() {

        System.out.println("\n========== TASKFLOW ==========");
        System.out.println("1. Ajouter une tâche");
        System.out.println("0. Quitter");
        System.out.println("==============================");
    }

    private int demanderChoix() {

        System.out.print("Votre choix : ");

        String saisie = scanner.nextLine().trim();

        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            return -1;
        }
    }


    // Demander les informations d'une nouvelle tâche

    private void demanderInformationsTache() {

        while (true) {

            System.out.println("\n====== AJOUTER UNE TÂCHE ======");
            System.out.println("Tapez /annuler pour annuler l'ajout.");

            // 1. Demander le titre
            System.out.print("Titre : ");
            String titre = scanner.nextLine().trim();

            if (titre.equalsIgnoreCase("/annuler")) {
                return;
            }

            if (titre.isBlank()) {
                System.out.println("Erreur : le titre est obligatoire.");
                continue;
            }

            // 2. Demander la priorité
            System.out.print(
                "Priorité (BASSE/NORMALE/ELEVEE) [NORMALE] : "
            );

            String saisiePriorite = scanner.nextLine().trim();

            if (saisiePriorite.equalsIgnoreCase("/annuler")) {
                return;
            }

            Priorite priorite;

            try {
                priorite = saisiePriorite.isEmpty()
                    ? Priorite.NORMALE
                    : Priorite.valueOf(
                        saisiePriorite.toUpperCase(Locale.ROOT)
                                    .replace('É', 'E')
                    );
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : priorité invalide.");
                continue;
            }

            // 3. Demander l'échéance
            System.out.print(
                "Échéance (AAAA-MM-JJ, facultative) : "
            );

            String saisieDate = scanner.nextLine().trim();

            if (saisieDate.equalsIgnoreCase("/annuler")) {
                return;
            }

            LocalDate echeance = null;

            try {
                if (!saisieDate.isEmpty()) {
                    echeance = LocalDate.parse(saisieDate);
                }
            } catch (DateTimeParseException e) {
                System.out.println("Erreur : date invalide.");
                continue;
            }

            // 4. Créer la tâche
            try {
                Task tache = taskManager.ajouterTache(
                    titre, priorite, echeance
                );

                System.out.println(
                    "Tâche créée avec succès ! Identifiant : "
                    + tache.getId()
                );

                return;

            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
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