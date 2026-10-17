package taskflow;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final TaskManager taskManager;
    private FileManager fileManager;

    // Constructeur d'origine pour compatibilité
    public ConsoleUI(TaskManager taskManager) {
        this.taskManager = taskManager;
        this.scanner = new Scanner(System.in);
    }

    // Nouveau constructeur pour l'injection du FileManager (US09)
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

                case 2 -> demanderEcheance();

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
        System.out.println("2. Ajouter ou modifier une échéance");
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

    private void demanderEcheance() {

        while (true) {

            System.out.println("\n===== GESTION DES ÉCHÉANCES =====");
            System.out.println("Tapez /annuler pour revenir au menu.");

            // 1. Demander l'identifiant
            System.out.print("Identifiant de la tâche : ");
            String saisieId = scanner.nextLine().trim();

            if (saisieId.equalsIgnoreCase("/annuler")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(saisieId);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Erreur : l'identifiant doit être un entier."
                );
                continue;
            }

            // 2. Demander la nouvelle échéance
            System.out.print("Échéance (AAAA-MM-JJ) : ");
            String saisieDate = scanner.nextLine().trim();

            if (saisieDate.equalsIgnoreCase("/annuler")) {
                return;
            }

            // 3. Modifier la tâche
            try {

                LocalDate echeance = LocalDate.parse(saisieDate);

                taskManager.definirEcheance(id, echeance);

                System.out.println(
                        "Échéance enregistrée avec succès pour la tâche #"
                                + id
                );

                return;

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Erreur : date invalide. Format attendu : AAAA-MM-JJ."
                );

            } catch (IllegalArgumentException e) {
                System.out.println(
                        "Erreur : " + e.getMessage()
                );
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
    // MÉTHODES AJOUTÉES (US 09)
    // ==========================================

    /**
     * US09 - Capturer les erreurs d'écriture lors de la sauvegarde
     */
    public void sauvegarderTaches() {
        if (fileManager == null) {
            afficherMessage("Erreur : Le gestionnaire de fichiers n'est pas configuré.");
            return;
        }
        try {
            fileManager.sauvegarder(taskManager.obtenirToutesLesTaches());
            afficherMessage("Sauvegarde effectuée avec succès.");
        } catch (IOException e) {
            afficherMessage("Erreur : Impossible de sauvegarder les tâches. " + e.getMessage());
        }
    }

    public void completerTache(int id) {
        try {
            taskManager.terminerTache(id);
            afficherMessage("Tâche #" + id + " marquée comme terminée avec succès.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            afficherMessage(e.getMessage());
        }
    }
}