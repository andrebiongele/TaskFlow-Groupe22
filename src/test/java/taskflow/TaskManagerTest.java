package taskflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskManagerTest {

    private TaskManager manager;

    @BeforeEach
    void initialiser() {
        manager = new TaskManager();
    }

    @Test
    @DisplayName("Un nouveau gestionnaire contient une liste vide")
    void listeInitialementVide() {

        // Arrange
        // Le gestionnaire est créé dans initialiser().

        // Act
        List<Task> taches = manager.obtenirToutesLesTaches();

        // Assert
        assertTrue(taches.isEmpty());
    }

    @Test
    @DisplayName("Les tâches reçoivent des identifiants successifs")
    void ajouterDeuxTaches() {

        // Arrange
        String titre1 = "Réviser Git";
        String titre2 = "Réviser Docker";

        // Act
        Task premiere = manager.ajouterTache(
            titre1, Priorite.NORMALE, null
        );

        Task deuxieme = manager.ajouterTache(
            titre2, Priorite.ELEVEE, null
        );

        // Assert
        assertAll(
            () -> assertEquals(1, premiere.getId()),
            () -> assertEquals(2, deuxieme.getId()),
            () -> assertEquals(
                2, manager.obtenirToutesLesTaches().size()
            )
        );
    }

    @Test
    @DisplayName("Une création invalide ne consomme pas un identifiant")
    void creationInvalide() {

        // Arrange
        String titreInvalide = "";

        // Act
        assertThrows(IllegalArgumentException.class, () ->
            manager.ajouterTache(
                titreInvalide, Priorite.NORMALE, null
            )
        );

        Task tache = manager.ajouterTache(
            "Tâche valide", Priorite.NORMALE, null
        );

        // Assert
        assertAll(
            () -> assertEquals(1, tache.getId()),
            () -> assertEquals(
                1, manager.obtenirToutesLesTaches().size()
            )
        );
    }

    @Test
    @DisplayName("La liste retournée ne peut pas être modifiée directement")
    void protegerListeTaches() {

        // Arrange
        manager.ajouterTache("Git", Priorite.NORMALE, null);

        // Act
        List<Task> taches = manager.obtenirToutesLesTaches();

        // Assert
        assertThrows(
            UnsupportedOperationException.class,
            taches::clear
        );

        assertEquals(
            1, manager.obtenirToutesLesTaches().size()
        );
    }

    @Test
    @DisplayName("Une tâche existante peut être terminée")
    void terminerTacheExistante() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Réviser Java", Priorite.NORMALE, null
        );

        // Act
        manager.terminerTache(tache.getId());

        // Assert
        assertEquals(Status.TERMINEE, tache.getStatus());
    }

    @Test
    @DisplayName("Une tâche déjà terminée ne peut pas être terminée à nouveau")
    void terminerTacheDeuxFois() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Réviser Maven", Priorite.NORMALE, null
        );

        manager.terminerTache(tache.getId());

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            manager.terminerTache(tache.getId())
        );

        assertEquals(Status.TERMINEE, tache.getStatus());
    }

    @Test
    @DisplayName("Un identifiant inconnu déclenche une exception")
    void identifiantInexistant() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Réviser Git", Priorite.NORMALE, null
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            manager.terminerTache(999)
        );

        assertAll(
            () -> assertEquals(Status.A_FAIRE, tache.getStatus()),
            () -> assertEquals(
                1, manager.obtenirToutesLesTaches().size()
            )
        );
    }

    @Test
    @DisplayName("La priorité d'une tâche peut être modifiée")
    void modifierPriorite() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Réviser Git", Priorite.BASSE, null
        );

        // Act
        manager.modifierPriorite(
            tache.getId(), Priorite.ELEVEE
        );

        // Assert
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Une priorité nulle est refusée")
    void refuserPrioriteNulle() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Réviser Git", Priorite.NORMALE, null
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            manager.modifierPriorite(tache.getId(), null)
        );

        assertEquals(Priorite.NORMALE, tache.getPriorite());
    }

    @Test
    @DisplayName("Une échéance peut être ajoutée à une tâche")
    void ajouterEcheance() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Livrer le projet", Priorite.ELEVEE, null
        );

        LocalDate date = LocalDate.of(2026, 12, 20);

        // Act
        manager.definirEcheance(tache.getId(), date);

        // Assert
        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Une échéance existante peut être modifiée")
    void modifierEcheance() {

        // Arrange
        LocalDate ancienne = LocalDate.of(2026, 12, 20);
        LocalDate nouvelle = LocalDate.of(2026, 12, 21);

        Task tache = manager.ajouterTache(
            "Livrer le projet", Priorite.ELEVEE, ancienne
        );

        // Act
        manager.definirEcheance(tache.getId(), nouvelle);

        // Assert
        assertEquals(nouvelle, tache.getEcheance());
    }

    @Test
    @DisplayName("Une échéance nulle est refusée lors de sa définition")
    void refuserEcheanceNulle() {

        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 20);

        Task tache = manager.ajouterTache(
            "Livrer le projet", Priorite.ELEVEE, date
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            manager.definirEcheance(tache.getId(), null)
        );

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("L'échéance d'une tâche peut être retirée")
    void retirerEcheance() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Livrer le projet",
            Priorite.ELEVEE,
            LocalDate.of(2026, 12, 20)
        );

        // Act
        manager.retirerEcheance(tache.getId());

        // Assert
        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Le rechargement utilise le plus grand identifiant existant")
    void rechargerTaches() {

        // Arrange
        manager.ajouterTache(
            "Ancienne tâche", Priorite.BASSE, null
        );

        List<Task> tachesChargees = List.of(
            new Task(10, "Docker", Priorite.ELEVEE, null),
            new Task(3, "Git", Priorite.NORMALE, null)
        );

        // Act
        manager.chargerTaches(tachesChargees);

        Task nouvelle = manager.ajouterTache(
            "Maven", Priorite.NORMALE, null
        );

        // Assert
        assertAll(
            () -> assertEquals(11, nouvelle.getId()),
            () -> assertEquals(
                3, manager.obtenirToutesLesTaches().size()
            ),
            () -> assertEquals(
                "Docker",
                manager.obtenirToutesLesTaches().get(0).getTitre()
            )
        );
    }

    @Test
    @DisplayName("Le rechargement d'une liste vide réinitialise les identifiants")
    void rechargerListeVide() {

        // Arrange
        manager.ajouterTache(
            "Ancienne tâche", Priorite.NORMALE, null
        );

        // Act
        manager.chargerTaches(List.of());

        Task nouvelle = manager.ajouterTache(
            "Nouvelle tâche", Priorite.NORMALE, null
        );

        // Assert
        assertAll(
            () -> assertEquals(1, nouvelle.getId()),
            () -> assertEquals(
                1, manager.obtenirToutesLesTaches().size()
            )
        );
    }

    @Test
    @DisplayName("Le rechargement d'une liste nulle est refusé")
    void refuserListeNulle() {

        // Arrange
        Task tache = manager.ajouterTache(
            "Git", Priorite.NORMALE, null
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            manager.chargerTaches(null)
        );

        assertEquals(
            List.of(tache), manager.obtenirToutesLesTaches()
        );
    }

    @Test
    @DisplayName("Refuser les identifiants dupliqués au rechargement")
    void refuserIdentifiantsDupliquesAuRechargement() {

        // Arrange
        TaskManager gestionnaire = new TaskManager();

        Task existante = gestionnaire.ajouterTache(
                "Tâche existante", Priorite.NORMALE, null);

        Task premiere = new Task(
                7, "Préparer le rapport",
                Priorite.NORMALE, null);

        Task deuxieme = new Task(
                7, "Vérifier le serveur",
                Priorite.ELEVEE, null);

        List<Task> tachesChargees = List.of(
                premiere, deuxieme);

        // Act et Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> gestionnaire.chargerTaches(tachesChargees)
        );

        // Les données existantes doivent rester intactes.
        assertEquals(
                List.of(existante),
                gestionnaire.obtenirToutesLesTaches()
        );

        // Le prochain identifiant doit rester correct.
        assertEquals(2, gestionnaire.ajouterTache(
                "Nouvelle tâche", Priorite.NORMALE, null
        ).getId());
    }
}