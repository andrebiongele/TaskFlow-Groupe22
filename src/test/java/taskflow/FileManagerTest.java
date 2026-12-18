package taskflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class FileManagerTest {

    @TempDir
    Path dossierTemporaire;

    private Path fichier;
    private FileManager fileManager;

    @BeforeEach
    void initialiser() {
        fichier = dossierTemporaire.resolve("data/tasks.properties");
        fileManager = new FileManager(fichier);
    }

    @Test
    @DisplayName("Un fichier absent donne une liste vide")
    void chargerFichierAbsent() throws IOException {

        // Arrange
        assertFalse(Files.exists(fichier));

        // Act
        List<Task> taches = fileManager.charger();

        // Assert
        assertTrue(taches.isEmpty());
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("La sauvegarde et le rechargement conservent tous les attributs")
    void sauvegarderEtRecharger() throws IOException {

        // Arrange
        Task premiere = new Task(
            7,
            "Réviser la sécurité",
            Priorite.ELEVEE,
            LocalDate.of(2026, 12, 20),
            Status.TERMINEE
        );

        Task deuxieme = new Task(
            12,
            "Préparer Docker",
            Priorite.NORMALE,
            null,
            Status.A_FAIRE
        );

        // Act
        fileManager.sauvegarder(List.of(premiere, deuxieme));

        FileManager nouveauGestionnaire = new FileManager(fichier);
        List<Task> resultat = nouveauGestionnaire.charger();

        // Assert
        assertTrue(Files.exists(fichier));
        assertEquals(2, resultat.size());

        verifierTache(premiere, resultat.get(0));
        verifierTache(deuxieme, resultat.get(1));
    }

    @Test
    @DisplayName("Une liste vide peut être sauvegardée et rechargée")
    void sauvegarderListeVide() throws IOException {

        // Arrange
        List<Task> taches = List.of();

        // Act
        fileManager.sauvegarder(taches);
        List<Task> resultat = fileManager.charger();

        // Assert
        assertTrue(Files.exists(fichier));
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Une nouvelle sauvegarde remplace les anciennes données")
    void remplacerSauvegarde() throws IOException {

        // Arrange
        Task ancienne = new Task(
            1, "Ancienne tâche", Priorite.BASSE, null
        );

        Task nouvelle = new Task(
            2, "Nouvelle tâche", Priorite.ELEVEE, null
        );

        fileManager.sauvegarder(List.of(ancienne));

        // Act
        fileManager.sauvegarder(List.of(nouvelle));
        List<Task> resultat = fileManager.charger();

        // Assert
        assertEquals(1, resultat.size());
        verifierTache(nouvelle, resultat.get(0));
    }

    @ParameterizedTest
    @CsvSource(
        value = {
            "task.count|-1",
            "task.count|abc",
            "task.count|3",
            "task.1.id|0",
            "task.1.id|abc",
            "task.2.id|7",
            "task.1.titre|''",
            "task.1.priorite|URGENTE",
            "task.1.echeance|2026-02-30",
            "task.1.statut|INCONNU"
        },
        delimiter = '|'
    )
    @DisplayName("Les données invalides sont refusées sans modifier le fichier")
    void refuserDonneesInvalides(
            String cle, String valeur) throws IOException {

        // Arrange
        Properties props = donneesValides();
        props.setProperty(cle, valeur);

        ecrireProprietes(props);
        byte[] avant = Files.readAllBytes(fichier);

        // Act et Assert
        assertThrows(IOException.class, fileManager::charger);

        assertArrayEquals(
            avant, Files.readAllBytes(fichier)
        );
    }

    @Test
    @DisplayName("L'absence de task.count est détectée")
    void refuserNombreAbsent() throws IOException {

        // Arrange
        Properties props = donneesValides();
        props.remove("task.count");
        ecrireProprietes(props);

        // Act
        IOException exception = assertThrows(
            IOException.class,
            fileManager::charger
        );

        // Assert
        assertTrue(
            exception.getMessage().contains("task.count")
        );
    }

    @Test
    @DisplayName("Une propriété obligatoire manquante est détectée")
    void refuserProprieteManquante() throws IOException {

        // Arrange
        Properties props = donneesValides();

        props.remove("task.1.titre");

        // On conserve le nombre de propriétés pour tester
        // spécifiquement l'absence de la clé attendue.
        props.setProperty("task.1.inconnu", "Valeur");

        ecrireProprietes(props);

        // Act
        IOException exception = assertThrows(
            IOException.class,
            fileManager::charger
        );

        // Assert
        assertTrue(
            exception.getMessage().contains("task.1.titre")
        );
    }

    @Test
    @DisplayName("Un fichier contenant une séquence Unicode invalide est refusé")
    void refuserFichierCorrompu() throws IOException {

        // Arrange
        Files.createDirectories(fichier.getParent());

        String contenu = "task.count=" + "\\" + "uZZZZ\n";
        Files.writeString(
            fichier, contenu, StandardCharsets.UTF_8
        );

        // Act
        IOException exception = assertThrows(
            IOException.class,
            fileManager::charger
        );

        // Assert
        assertAll(
            () -> assertTrue(
                exception.getMessage().contains("corrompu")
            ),
            () -> assertEquals(
                contenu, Files.readString(fichier)
            )
        );
    }

    @Test
    @DisplayName("Une destination impossible provoque une erreur de sauvegarde")
    void echecSauvegarde() throws IOException {

        // Arrange
        Path obstacle = dossierTemporaire.resolve("obstacle");

        // Un fichier ordinaire ne peut pas contenir un dossier.
        Files.writeString(obstacle, "Ne pas modifier");

        FileManager gestionnaireInvalide = new FileManager(
            obstacle.resolve("tasks.properties")
        );

        // Act et Assert
        assertThrows(IOException.class, () ->
            gestionnaireInvalide.sauvegarder(List.of())
        );

        assertEquals(
            "Ne pas modifier", Files.readString(obstacle)
        );
    }

    @Test
    @DisplayName("Une sauvegarde invalide ne détruit pas les données existantes")
    void protegerSauvegardeExistante() throws IOException {

        // Arrange
        Task tache = new Task(
            1, "Document important", Priorite.ELEVEE, null
        );

        fileManager.sauvegarder(List.of(tache));

        byte[] avant = Files.readAllBytes(fichier);

        // Act et Assert
        assertThrows(NullPointerException.class, () ->
            fileManager.sauvegarder(null)
        );

        assertThrows(NullPointerException.class, () ->
            fileManager.sauvegarder(
                Arrays.asList(tache, null)
            )
        );

        assertArrayEquals(
            avant, Files.readAllBytes(fichier)
        );
    }

    // ==========================================
    // MÉTHODES UTILITAIRES DES TESTS
    // ==========================================

    private void verifierTache(Task attendue, Task obtenue) {
        assertAll(
            () -> assertEquals(
                attendue.getId(), obtenue.getId()
            ),
            () -> assertEquals(
                attendue.getTitre(), obtenue.getTitre()
            ),
            () -> assertEquals(
                attendue.getPriorite(), obtenue.getPriorite()
            ),
            () -> assertEquals(
                attendue.getEcheance(), obtenue.getEcheance()
            ),
            () -> assertEquals(
                attendue.getStatus(), obtenue.getStatus()
            )
        );
    }

    private void ecrireProprietes(Properties props)
            throws IOException {

        Files.createDirectories(fichier.getParent());

        try (Writer writer = Files.newBufferedWriter(
                fichier, StandardCharsets.UTF_8)) {
            props.store(writer, "Donnees de test");
        }
    }

    private Properties donneesValides() {

        Properties props = new Properties();

        props.setProperty("task.count", "2");

        props.setProperty("task.1.id", "7");
        props.setProperty("task.1.titre", "Git");
        props.setProperty("task.1.priorite", "ELEVEE");
        props.setProperty("task.1.echeance", "2026-12-20");
        props.setProperty("task.1.statut", "TERMINEE");

        props.setProperty("task.2.id", "12");
        props.setProperty("task.2.titre", "Docker");
        props.setProperty("task.2.priorite", "NORMALE");
        props.setProperty("task.2.echeance", "");
        props.setProperty("task.2.statut", "A_FAIRE");

        return props;
    }
}