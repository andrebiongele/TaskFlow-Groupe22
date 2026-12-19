package taskflow;

import java.nio.file.Path;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConsoleUI {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ConsoleUI.class);

    private static final int OPTION_QUITTER = 0;
    private static final int OPTION_AJOUTER_TACHE = 1;
    private static final int OPTION_AJOUTER_OU_MODIFIER_ECHEANCE = 2;
    private static final int OPTION_SAUVEGARDER_TACHES = 3;
    private static final int OPTION_AFFICHER_TACHES = 4;
    private static final int OPTION_TERMINER_TACHE = 5;
    private static final int OPTION_MODIFIER_PRIORITE = 6;
    private static final int OPTION_RETIRER_ECHEANCE = 7;
    private static final int OPTION_EXPORTER_EXCEL = 8;
    private static final int OPTION_RAPPORT_QUOTIDIEN = 9;

    private final Scanner scanner;
    private final TaskManager taskManager;
    private final FileManager fileManager;
    private final Configuration configuration;

    private final ExcelExporter excelExporter = new ExcelExporter();
    private final RapportService rapportService = new RapportService();

    // Constructeur historique, conserve pour la compatibilite.
    public ConsoleUI(TaskManager taskManager) {
        this(taskManager, null, null);
    }

    // US09 : gestionnaire utilise pour la sauvegarde explicite.
    public ConsoleUI(TaskManager taskManager, FileManager fileManager) {
        this(taskManager, fileManager, null);
    }

    // B2/B4 : prise en charge de la configuration.
    public ConsoleUI(
            TaskManager taskManager,
            FileManager fileManager,
            Configuration configuration) {

        this.taskManager = Objects.requireNonNull(taskManager);
        this.fileManager = fileManager;
        this.configuration = configuration;
        this.scanner = new Scanner(System.in);
    }

    public void demarrer() {
        while (true) {
            afficherMenu();
            int choix = demanderChoix();

            switch (choix) {
                case OPTION_AJOUTER_TACHE -> demanderInformationsTache();
                case OPTION_AJOUTER_OU_MODIFIER_ECHEANCE -> demanderEcheance();
                case OPTION_SAUVEGARDER_TACHES -> sauvegarderTaches();
                case OPTION_AFFICHER_TACHES -> afficherTaches();
                case OPTION_TERMINER_TACHE -> demanderTerminaisonTache();
                case OPTION_MODIFIER_PRIORITE -> demanderModificationPriorite();
                case OPTION_RETIRER_ECHEANCE -> demanderRetraitEcheance();
                case OPTION_EXPORTER_EXCEL -> demanderExportExcel();
                case OPTION_RAPPORT_QUOTIDIEN -> genererRapportQuotidien();

                case OPTION_QUITTER -> {
                    afficherMessage("Au revoir !");
                    return;
                }

                default -> {
                    LOGGER.warn("Option de menu invalide : {}", choix);
                    afficherMessage("Erreur : option invalide.");
                }
            }
        }
    }

    private void afficherMenu() {
        System.out.println("\n========== TASKFLOW ==========");
        System.out.println(OPTION_AJOUTER_TACHE + ". Ajouter une tâche");
        System.out.println(OPTION_AJOUTER_OU_MODIFIER_ECHEANCE
                + ". Ajouter ou modifier une échéance");

        if (fileManager != null) {
            System.out.println(OPTION_SAUVEGARDER_TACHES
                    + ". Sauvegarder les tâches");
        }

        System.out.println(OPTION_AFFICHER_TACHES + ". Afficher les tâches");
        System.out.println(OPTION_TERMINER_TACHE + ". Terminer une tâche");
        System.out.println(OPTION_MODIFIER_PRIORITE + ". Modifier la priorité");
        System.out.println(OPTION_RETIRER_ECHEANCE + ". Retirer une échéance");
        System.out.println(OPTION_EXPORTER_EXCEL
                + ". Exporter les tâches vers Excel");
        System.out.println(OPTION_RAPPORT_QUOTIDIEN
                + ". Générer le rapport quotidien");
        System.out.println(OPTION_QUITTER + ". Quitter");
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

    // US01 : ajouter une tâche.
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
                LOGGER.warn("Tentative de creation avec un titre vide");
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
                        : convertirPriorite(saisiePriorite);
            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : priorité invalide.");
                continue;
            }

            System.out.print("Échéance (AAAA-MM-JJ, facultative) : ");
            String saisieDate = scanner.nextLine().trim();

            if (saisieDate.equalsIgnoreCase("/annuler")) {
                return;
            }

            LocalDate echeance;

            try {
                echeance = convertirEcheanceFacultative(saisieDate);
            } catch (DateTimeParseException e) {
                LOGGER.warn("Date invalide lors de la creation d'une tache");
                afficherMessage("Erreur : date invalide.");
                continue;
            }

            try {
                creerTacheEtConfirmer(titre, priorite, echeance);
                return;
            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

    // US06 et US07 : ajouter ou modifier une echeance.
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
                LOGGER.warn("Saisie d'un identifiant non numerique");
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

                afficherMessage(
                        "Échéance enregistrée avec succès pour la tâche #" + id);
                return;

            } catch (DateTimeParseException e) {
                LOGGER.warn("Date invalide lors de la modification d'une echeance");
                afficherMessage(
                        "Erreur : date invalide. Format attendu : AAAA-MM-JJ.");

            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

    // US09 et US14 : sauvegarde explicite.
    public void sauvegarderTaches() {
        if (fileManager == null) {
            LOGGER.error("Gestionnaire de fichiers non configure");
            afficherMessage("Erreur : gestionnaire de fichiers non configuré.");
            return;
        }

        try {
            fileManager.sauvegarder(taskManager.obtenirToutesLesTaches());
            afficherMessage("Sauvegarde effectuée avec succès.");

        } catch (IOException e) {
            LOGGER.error("Echec de sauvegarde des taches", e);
            afficherMessage(
                    "Erreur : impossible de sauvegarder les tâches. "
                            + e.getMessage());
        }
    }

    // US02 : consulter les tâches.
    private void afficherTaches() {
        List<Task> taches = taskManager.obtenirToutesLesTaches();

        if (taches.isEmpty()) {
            afficherMessage("Aucune tâche enregistrée.");
            return;
        }

        System.out.println("\n===== LISTE DES TÂCHES =====");

        for (Task t : taches) {
            System.out.println("------------------------------");
            System.out.println("ID : " + t.getId());
            System.out.println("Titre : " + t.getTitre());
            System.out.println("Priorité : " + t.getPriorite());
            System.out.println("Statut : " + t.getStatus());
            System.out.println("Échéance : "
                    + (t.getEcheance() == null ? "Aucune" : t.getEcheance()));
        }
    }

    // US04 : terminer une tâche.
    private void demanderTerminaisonTache() {
        while (true) {
            System.out.println("\n===== TERMINER UNE TÂCHE =====");
            System.out.print("Identifiant (/annuler pour revenir) : ");

            String saisie = scanner.nextLine().trim();

            if (saisie.equalsIgnoreCase("/annuler")) {
                return;
            }

            try {
                int id = Integer.parseInt(saisie);
                taskManager.terminerTache(id);

                afficherMessage("Tâche #" + id + " terminée avec succès.");
                return;

            } catch (NumberFormatException e) {
                LOGGER.warn("Saisie d'un identifiant non numerique");
                afficherMessage("Erreur : l'identifiant doit être un entier.");

            } catch (IllegalArgumentException | IllegalStateException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

    // US05 : modifier la priorite d'une tâche.
    private void demanderModificationPriorite() {
        while (true) {
            System.out.println("\n===== MODIFIER LA PRIORITÉ =====");
            System.out.print("Identifiant (/annuler pour revenir) : ");

            String saisieId = scanner.nextLine().trim();

            if (saisieId.equalsIgnoreCase("/annuler")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(saisieId);
            } catch (NumberFormatException e) {
                LOGGER.warn("Saisie d'un identifiant non numerique");
                afficherMessage("Erreur : l'identifiant doit être un entier.");
                continue;
            }

            System.out.print("Nouvelle priorité (BASSE/NORMALE/ELEVEE) : ");
            String saisiePriorite = scanner.nextLine().trim();

            if (saisiePriorite.equalsIgnoreCase("/annuler")) {
                return;
            }

            try {
                Priorite priorite = convertirPriorite(saisiePriorite);
                taskManager.modifierPriorite(id, priorite);

                afficherMessage(
                        "Priorité de la tâche #" + id
                                + " modifiée avec succès.");
                return;

            } catch (IllegalArgumentException e) {
                afficherMessage(
                        "Erreur : identifiant ou priorité invalide. "
                                + e.getMessage());
            }
        }
    }

    // US08 : retirer une echeance.
    private void demanderRetraitEcheance() {
        while (true) {
            System.out.println("\n===== RETIRER UNE ÉCHÉANCE =====");
            System.out.print("Identifiant (/annuler pour revenir) : ");

            String saisie = scanner.nextLine().trim();

            if (saisie.equalsIgnoreCase("/annuler")) {
                return;
            }

            try {
                int id = Integer.parseInt(saisie);
                taskManager.retirerEcheance(id);

                afficherMessage("Échéance retirée pour la tâche #" + id + ".");
                return;

            } catch (NumberFormatException e) {
                LOGGER.warn("Saisie d'un identifiant non numerique");
                afficherMessage("Erreur : l'identifiant doit être un entier.");

            } catch (IllegalArgumentException e) {
                afficherMessage("Erreur : " + e.getMessage());
            }
        }
    }

    private void creerTacheEtConfirmer(
            String titre,
            Priorite priorite,
            LocalDate echeance) {

        Task tache = taskManager.ajouterTache(titre, priorite, echeance);

        afficherMessage(
                "Tâche créée avec succès ! Identifiant : " + tache.getId());
    }

    private LocalDate convertirEcheanceFacultative(String saisie) {
        if (saisie.isEmpty()) {
            return null;
        }

        return LocalDate.parse(saisie);
    }

    private Priorite convertirPriorite(String saisie) {
        try {
            return Priorite.valueOf(
                    saisie.toUpperCase(Locale.ROOT)
                            .replace('É', 'E'));

        } catch (IllegalArgumentException e) {
            LOGGER.warn("Saisie de priorite invalide");
            throw e;
        }
    }

    // US15 et US16 : exportation Excel.
    private void demanderExportExcel() {
        System.out.println("\n===== EXPORTATION EXCEL =====");
        System.out.println("Tapez /annuler pour revenir au menu.");
        System.out.print("Destination du fichier [tasks.xlsx] : ");

        String saisie = scanner.nextLine().trim();

        if (saisie.equalsIgnoreCase("/annuler")) {
            return;
        }

        if (saisie.isEmpty()) {
            saisie = "tasks.xlsx";
        }

        try {
            Path destination = Path.of(saisie);

            // B2 : utiliser le dossier configure pour les chemins relatifs.
            if (!destination.isAbsolute() && configuration != null) {
                Path dossierExports = configuration.getDossierExports();

                if (!dossierExports.equals(Path.of("."))) {
                    destination = dossierExports.resolve(destination);
                }
            }

            excelExporter.exporter(
                    taskManager.obtenirToutesLesTaches(),
                    destination);

            afficherMessage(
                    "Export Excel effectué avec succès : " + destination);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("Destination ou parametre d'export Excel invalide");
            afficherMessage("Erreur : " + e.getMessage());

        } catch (IOException e) {
            LOGGER.error("Echec de l'export Excel", e);
            afficherMessage(
                    "Erreur : impossible d'exporter les tâches. "
                            + e.getMessage());
        }
    }

    // B4 : generation du rapport quotidien.
    private void genererRapportQuotidien() {
        System.out.println("\n===== RAPPORT QUOTIDIEN =====");

        String resume = rapportService.genererResume(
                taskManager.obtenirToutesLesTaches(),
                LocalDate.now());

        System.out.println(resume);

        if (configuration == null) {
            afficherMessage(
                    "Erreur : configuration du rapport indisponible.");
            return;
        }

        System.out.println(
                "URL du service : " + configuration.getRapportsUrl());

        System.out.println(
                "Clé masquée : " + configuration.getCleMasquee());

        afficherMessage("Envoi du rapport simulé avec succès.");
    }

    private void afficherMessage(String message) {
        System.out.println(message);
    }
}