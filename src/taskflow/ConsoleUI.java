package taskflow;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

public class ConsoleUI {

    private final Scanner scanner;
    private final TaskManager taskManager;
    private final FileManager fileManager;

    // Conserve la compatibilité avec Main.java actuel.
    public ConsoleUI(TaskManager taskManager) {
        this(taskManager, null);
    }

    // US09 : injection du gestionnaire de sauvegarde.
    public ConsoleUI(TaskManager taskManager, FileManager fileManager) {
        this.taskManager = Objects.requireNonNull(taskManager);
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
<<<<<<< HEAD

                case 3 -> demanderRetraitEcheance();

=======
                case 3 -> sauvegarderTaches();
>>>>>>> origin/main
                case 0 -> {
                    afficherMessage("Au revoir !");
                    return;
                }
                default -> afficherMessage("Erreur : option invalide.");
            }
        }
    }

    private void afficherMenu() {
        System.out.println("\n========== TASKFLOW ==========");
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Ajouter ou modifier une échéance");
<<<<<<< HEAD
        System.out.println("3. Retirer une échéance");
=======
        if (fileManager != null) {
            System.out.println("3. Sauvegarder les tâches");
        }
>>>>>>> origin/main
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

    // US01 : conserve l'ajout et les validations existantes.
    private void demanderInformationsTache() {
        while (true) {
            System.out.println("\n====== AJOUTER UNE TÂCHE ======");
            System.out.println("Tapez /annuler pour annuler l'ajout.");

            System.out.print("Titre : ");
            String titre = scanner.nextLine().trim();
            if (titre.equalsIgnoreCase("/annuler")) {
                return;
            }
            if (titre.isBlank()) {
                afficherMessage("Erreur : le titre est obligatoire.");
                continue;
            }

            System.out.print("Priorité (BASSE/NORMALE/ELEVEE) [NORMALE] : ");
            String saisiePriorite = scanner.nextLine().trim();
            if (saisiePriorite.equalsIgnoreCase("/annuler")) {
                return;
            }

            Priorite priorite;
            try {
                priorite = saisiePriorite.isEmpty()
                        ? Priorite.NORMALE
                        : Priorite.valueOf(saisiePriorite
                                .toUpperCase(Locale.ROOT)
                                .replace('É', 'E'));
            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : priorité invalide.");
                continue;
            }

            System.out.print("Échéance (AAAA-MM-JJ, facultative) : ");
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
                afficherMessage("Erreur : date invalide.");
                continue;
            }

            try {
                Task tache = taskManager.ajouterTache(titre, priorite, echeance);
                afficherMessage("Tâche créée avec succès ! Identifiant : "
                        + tache.getId());
                return;
            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

    // US06 et US07 : gestion des échéances déjà intégrée par A.
    private void demanderEcheance() {
        while (true) {
            System.out.println("\n===== GESTION DES ÉCHÉANCES =====");
            System.out.println("Tapez /annuler pour revenir au menu.");

            System.out.print("Identifiant de la tâche : ");
            String saisieId = scanner.nextLine().trim();
            if (saisieId.equalsIgnoreCase("/annuler")) {
                return;
            }

            int id;
            try {
                id = Integer.parseInt(saisieId);
            } catch (NumberFormatException e) {
                afficherMessage("Erreur : l'identifiant doit être un entier.");
                continue;
            }

            System.out.print("Échéance (AAAA-MM-JJ) : ");
            String saisieDate = scanner.nextLine().trim();
            if (saisieDate.equalsIgnoreCase("/annuler")) {
                return;
            }

            try {
                LocalDate echeance = LocalDate.parse(saisieDate);
                taskManager.definirEcheance(id, echeance);
                afficherMessage("Échéance enregistrée avec succès pour la tâche #"
                        + id);
                return;
            } catch (DateTimeParseException e) {
                afficherMessage("Erreur : date invalide. Format attendu : AAAA-MM-JJ.");
            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

<<<<<<< HEAD
    // 4. Retirer une échéance
private void demanderRetraitEcheance() {

    System.out.println("\n===== RETIRER UNE ÉCHÉANCE =====");
    System.out.print("Identifiant de la tâche (/annuler pour revenir) : ");

    String saisie = scanner.nextLine().trim();

    if (saisie.equalsIgnoreCase("/annuler")) {
        return;
    }

    try {
        int id = Integer.parseInt(saisie);

        taskManager.retirerEcheance(id);

        System.out.println(
            "Échéance retirée avec succès pour la tâche #" + id
        );

    } catch (NumberFormatException e) {
        System.out.println("Erreur : l'identifiant doit être un entier.");

    } catch (IllegalArgumentException e) {
        System.out.println("Erreur : " + e.getMessage());
    }
}

=======
    // US09 : succès uniquement lorsque l'écriture a réellement réussi.
    public void sauvegarderTaches() {
        if (fileManager == null) {
            afficherMessage("Erreur : gestionnaire de fichiers non configuré.");
            return;
        }
>>>>>>> origin/main

        try {
            fileManager.sauvegarder(taskManager.obtenirToutesLesTaches());
            afficherMessage("Sauvegarde effectuée avec succès.");
        } catch (IOException e) {
            afficherMessage("Erreur : impossible de sauvegarder les tâches. "
                    + e.getMessage());
        }
    }

    // Placeholder US02 : à remplacer lors de l'intégration de B.
    private void afficherTaches() {
        throw new UnsupportedOperationException(
                "Affichage des tâches : non implémenté");
    }

    private void afficherMessage(String message) {
        System.out.println(message);
    }
}
