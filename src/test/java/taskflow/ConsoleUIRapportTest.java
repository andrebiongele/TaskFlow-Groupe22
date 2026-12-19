package taskflow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleUIRapportTest {

    @Test
    @DisplayName("L'option 9 affiche le rapport et revient au menu")
    void rapportQuotidienDepuisMenu() {

        // Arrange
        String saisie = "9\n0\n";

        ByteArrayInputStream entree = new ByteArrayInputStream(
                saisie.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        PrintStream sortieOriginale = System.out;
        java.io.InputStream entreeOriginale = System.in;

        try {
            System.setIn(entree);
            System.setOut(new PrintStream(
                    sortie, true, StandardCharsets.UTF_8));

            Properties parametres = new Properties();

            Configuration configuration = Configuration.charger(
                    Map.of(
                            "APP_ENV", "test",
                            "RAPPORTS_CLE", "TEST123456789"
                    ),
                    parametres
            );

            TaskManager taskManager = new TaskManager();

            ConsoleUI console = new ConsoleUI(
                    taskManager,
                    null,
                    configuration
            );

            // Act
            console.demarrer();

            String resultat = sortie.toString(StandardCharsets.UTF_8);

            // Assert
            assertAll(
                    () -> assertTrue(resultat.contains(
                            "9. Générer le rapport quotidien")),
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches à faire : 0")),
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches terminées : 0")),
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches en retard : 0")),
                    () -> assertTrue(resultat.contains(
                            "URL du service : ")),
                    () -> assertTrue(resultat.contains(
                            "Clé masquée : TEST****")),
                    () -> assertTrue(resultat.contains(
                            "Envoi du rapport simulé avec succès.")),
                    () -> assertTrue(resultat.contains("Au revoir !")),
                    () -> assertFalse(resultat.contains("TEST123456789"))
            );

        } finally {
            System.setIn(entreeOriginale);
            System.setOut(sortieOriginale);
        }
    }

    @Test
    @DisplayName("L'option 9 affiche correctement un rapport avec des tâches mixtes")
    void rapportQuotidienListeMixte() {

        // Arrange
        String saisie = "9\n0\n";

        ByteArrayInputStream entree = new ByteArrayInputStream(
                saisie.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        PrintStream sortieOriginale = System.out;
        java.io.InputStream entreeOriginale = System.in;

        try {
            System.setIn(entree);
            System.setOut(new PrintStream(
                    sortie, true, StandardCharsets.UTF_8));

            Configuration configuration = Configuration.charger(
                    Map.of(
                            "APP_ENV", "test",
                            "RAPPORTS_CLE", "TEST123456789"
                    ),
                    new Properties()
            );

            TaskManager taskManager = new TaskManager();

            taskManager.ajouterTache(
                    "Documentation",
                    Priorite.NORMALE,
                    LocalDate.now().plusDays(1)
            );

            Task terminee = taskManager.ajouterTache(
                    "Serveur",
                    Priorite.ELEVEE,
                    LocalDate.now().minusDays(1)
            );

            taskManager.terminerTache(terminee.getId());

            ConsoleUI console = new ConsoleUI(
                    taskManager,
                    null,
                    configuration
            );

            // Act
            console.demarrer();

            String resultat = sortie.toString(StandardCharsets.UTF_8);

            // Assert
            assertAll(
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches à faire : 1")),
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches terminées : 1")),
                    () -> assertTrue(resultat.contains(
                            "Nombre de tâches en retard : 0")),
                    () -> assertTrue(resultat.contains(
                            "Clé masquée : TEST****")),
                    () -> assertTrue(resultat.contains(
                            "Envoi du rapport simulé avec succès.")),
                    () -> assertTrue(resultat.contains("Au revoir !")),
                    () -> assertFalse(resultat.contains("TEST123456789")),
                    () -> assertEquals(
                            2,
                            taskManager.obtenirToutesLesTaches().size())
            );

        } finally {
            System.setIn(entreeOriginale);
            System.setOut(sortieOriginale);
        }
    }
}
