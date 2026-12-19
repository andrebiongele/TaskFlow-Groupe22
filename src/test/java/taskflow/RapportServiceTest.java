package taskflow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RapportServiceTest {

    private final RapportService service = new RapportService();

    private final LocalDate reference = LocalDate.of(2026, 12, 19);

    @Test
    @DisplayName("Une liste vide produit un rapport avec zéro tâche")
    void rapportListeVide() {

        // Arrange
        List<Task> taches = List.of();

        // Act
        String resultat = service.genererResume(taches, reference);

        // Assert
        assertAll(
                () -> assertTrue(resultat.contains("à faire : 0")),
                () -> assertTrue(resultat.contains("terminées : 0")),
                () -> assertTrue(resultat.contains("en retard : 0"))
        );
    }

    @Test
    @DisplayName("Le rapport compte les tâches à faire")
    void rapportTachesAFaire() {

        // Arrange
        Task tache = new Task(
                1, "Étudier", Priorite.NORMALE,
                reference.plusDays(1));

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertTrue(resultat.contains("à faire : 1"));
    }

    @Test
    @DisplayName("Le rapport compte les tâches terminées")
    void rapportTachesTerminees() {

        // Arrange
        Task tache = new Task(
                1, "Projet terminé", Priorite.NORMALE,
                reference.minusDays(1));

        tache.terminer();

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertAll(
                () -> assertTrue(resultat.contains("terminées : 1")),
                () -> assertTrue(resultat.contains("en retard : 0"))
        );
    }

    @Test
    @DisplayName("Le rapport compte correctement une liste mixte")
    void rapportListeMixte() {

        // Arrange
        Task aFaire = new Task(
                1, "Tâche à faire", Priorite.NORMALE,
                reference.plusDays(1));

        Task enRetard = new Task(
                2, "Tâche en retard", Priorite.NORMALE,
                reference.minusDays(1));

        Task terminee = new Task(
                3, "Tâche terminée", Priorite.NORMALE,
                reference.minusDays(1));

        terminee.terminer();

        // Act
        String resultat = service.genererResume(
                List.of(aFaire, enRetard, terminee),
                reference);

        // Assert
        assertAll(
                () -> assertTrue(resultat.contains("à faire : 2")),
                () -> assertTrue(resultat.contains("terminées : 1")),
                () -> assertTrue(resultat.contains("en retard : 1"))
        );
    }

    @Test
    @DisplayName("Une tâche dont l'échéance était hier est en retard")
    void rapportEcheanceHier() {

        // Arrange
        Task tache = new Task(
                1, "Tâche hier", Priorite.NORMALE,
                reference.minusDays(1));

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertTrue(resultat.contains("en retard : 1"));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est aujourd'hui n'est pas en retard")
    void rapportEcheanceAujourdhui() {

        // Arrange
        Task tache = new Task(
                1, "Tâche aujourd'hui", Priorite.NORMALE,
                reference);

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertTrue(resultat.contains("en retard : 0"));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est demain n'est pas en retard")
    void rapportEcheanceDemain() {

        // Arrange
        Task tache = new Task(
                1, "Tâche demain", Priorite.NORMALE,
                reference.plusDays(1));

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertTrue(resultat.contains("en retard : 0"));
    }

    @Test
    @DisplayName("Une tâche terminée avec une échéance passée n'est pas en retard")
    void rapportTermineeEcheancePassee() {

        // Arrange
        Task tache = new Task(
                1, "Tâche terminée", Priorite.NORMALE,
                reference.minusDays(3));

        tache.terminer();

        // Act
        String resultat = service.genererResume(
                List.of(tache), reference);

        // Assert
        assertAll(
                () -> assertTrue(resultat.contains("terminées : 1")),
                () -> assertTrue(resultat.contains("en retard : 0"))
        );
    }
}
