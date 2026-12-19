package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    @DisplayName("Une nouvelle tâche possède les attributs attendus")
    void creerTacheValide() {

        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 20);

        // Act
        Task tache = new Task(
            1, "Réviser Git", Priorite.ELEVEE, date
        );

        // Assert
        assertAll(
            () -> assertEquals(1, tache.getId()),
            () -> assertEquals("Réviser Git", tache.getTitre()),
            () -> assertEquals(Priorite.ELEVEE, tache.getPriorite()),
            () -> assertEquals(date, tache.getEcheance()),
            () -> assertEquals(Status.A_FAIRE, tache.getStatus())
        );
    }

    @Test
    @DisplayName("Une tâche peut être créée sans échéance")
    void creerTacheSansEcheance() {

        // Arrange
        String titre = "Réviser Maven";

        // Act
        Task tache = new Task(
            1, titre, Priorite.NORMALE, null
        );

        // Assert
        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Un titre vide est refusé")
    void refuserTitreVide() {

        // Arrange
        String titre = "";

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            new Task(1, titre, Priorite.NORMALE, null)
        );
    }

    @ParameterizedTest
    @CsvSource({
        "0, false",
        "1, true",
        "2, true"
    })
    @DisplayName("Validation des identifiants autour de la limite minimale")
    void verifierLimiteIdentifiant(int id, boolean valide) {

        // Arrange
        String titre = "Tester les identifiants";

        // Act et Assert
        if (valide) {
            Task tache = new Task(
                id, titre, Priorite.NORMALE, null
            );

            assertEquals(id, tache.getId());
        } else {
            assertThrows(IllegalArgumentException.class, () ->
                new Task(id, titre, Priorite.NORMALE, null)
            );
        }
    }

    @Test
    @DisplayName("Terminer une tâche modifie son statut")
    void terminerTache() {

        // Arrange
        Task tache = new Task(
            1, "Réviser Docker", Priorite.NORMALE, null
        );

        // Act
        tache.terminer();

        // Assert
        assertEquals(Status.TERMINEE, tache.getStatus());
    }

    @Test
    @DisplayName("Il est impossible de terminer deux fois une tâche")
    void refuserDoubleTerminaison() {

        // Arrange
        Task tache = new Task(
            1, "Réviser Docker", Priorite.NORMALE, null
        );
        tache.terminer();

        // Act et Assert
        assertThrows(
            IllegalArgumentException.class,
            tache::terminer
        );

        assertEquals(Status.TERMINEE, tache.getStatus());
    }

    @Test
    @DisplayName("La priorité d'une tâche peut être modifiée")
    void modifierPriorite() {

        // Arrange
        Task tache = new Task(
            1, "Réviser Java", Priorite.BASSE, null
        );

        // Act
        tache.setPriorite(Priorite.ELEVEE);

        // Assert
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Une priorité nulle est refusée lors de la modification")
    void refuserPrioriteNulle() {

        // Arrange
        Task tache = new Task(
            1, "Réviser Java", Priorite.NORMALE, null
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            tache.setPriorite(null)
        );

        assertEquals(Priorite.NORMALE, tache.getPriorite());
    }

    @ParameterizedTest
    @CsvSource({
        "-1, true",
        "0, false",
        "1, false"
    })
    @DisplayName("Détection du retard autour de la date limite")
    void verifierLimiteRetard(int decalage, boolean attendu) {

        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 18);

        Task tache = new Task(
            1,
            "Livrer TaskFlow",
            Priorite.ELEVEE,
            reference.plusDays(decalage)
        );

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Une tâche terminée ne peut pas être en retard")
    void tacheTermineeNonEnRetard() {

        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 18);

        Task tache = new Task(
            1,
            "Livrer TaskFlow",
            Priorite.ELEVEE,
            reference.minusDays(1),
            Status.TERMINEE
        );

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche sans échéance ne peut pas être en retard")
    void tacheSansEcheanceNonEnRetard() {

        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 18);

        Task tache = new Task(
            1,
            "Réviser Maven",
            Priorite.NORMALE,
            null
        );

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une date de référence nulle est refusée")
    void refuserDateReferenceNulle() {

        // Arrange
        Task tache = new Task(
            1,
            "Réviser Git",
            Priorite.NORMALE,
            null
        );

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            tache.estEnRetard(null)
        );
    }
}