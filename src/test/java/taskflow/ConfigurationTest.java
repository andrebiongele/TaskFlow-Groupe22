package taskflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires de Configuration (issue B5).
 *
 * Les données sont fournies directement à Configuration.charger(...) :
 * aucune variable système réelle n'est lue ni modifiée.
 * La clé de test est générée en mémoire (UUID) : aucun secret réel.
 */
class ConfigurationTest {

    private Map<String, String> environnement;
    private Properties parametresJava;
    private String cleDeTest;

    @BeforeEach
    void preparer() {
        cleDeTest = UUID.randomUUID().toString();
        environnement = new HashMap<>();
        environnement.put("RAPPORTS_CLE", cleDeTest);
        parametresJava = new Properties();
    }

    // ---------------------------------------------------------------
    // 1. Profil par défaut
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Sans APP_ENV, le profil dev est utilisé par défaut")
    void profilDevParDefaut() {

        // Arrange : APP_ENV absent de l'environnement

        // Act
        Configuration config = Configuration.charger(environnement, parametresJava);

        // Assert
        assertAll(
            () -> assertEquals("dev", config.getEnvironnement()),
            () -> assertEquals("https://rapports-dev.example.invalid",
                    config.getRapportsUrl())
        );
    }

    // ---------------------------------------------------------------
    // 2. Fichier du profil > fichier de base
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "Profil {0} : URL {1}")
    @CsvSource({
        "dev,  https://rapports-dev.example.invalid",
        "test, https://rapports-test.example.invalid",
        "prod, https://rapports-prod.example.invalid"
    })
    @DisplayName("Le fichier du profil complète la base et fournit son URL")
    void fichierDuProfilAppliqueSurLaBase(String profil, String urlAttendue) {

        // Arrange
        environnement.put("APP_ENV", profil);

        // Act
        Configuration config = Configuration.charger(environnement, parametresJava);

        // Assert : URL du profil, chemins communs de application.properties
        assertAll(
            () -> assertEquals(profil, config.getEnvironnement()),
            () -> assertEquals(urlAttendue, config.getRapportsUrl()),
            () -> assertEquals(Path.of("data/tasks.properties"),
                    config.getCheminDonnees()),
            () -> assertEquals(Path.of("."), config.getDossierExports())
        );
    }

    // ---------------------------------------------------------------
    // 3. Variable d'environnement > fichiers
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Les variables d'environnement l'emportent sur les fichiers")
    void environnementPrioritaireSurFichiers() {

        // Arrange
        environnement.put("APP_ENV", "prod");
        environnement.put("TASKFLOW_DONNEES", "/var/taskflow/donnees.properties");
        environnement.put("TASKFLOW_EXPORTS", "/var/taskflow/exports");
        environnement.put("RAPPORTS_URL", "https://rapports-autre.example.invalid");

        // Act
        Configuration config = Configuration.charger(environnement, parametresJava);

        // Assert
        assertAll(
            () -> assertEquals(Path.of("/var/taskflow/donnees.properties"),
                    config.getCheminDonnees()),
            () -> assertEquals(Path.of("/var/taskflow/exports"),
                    config.getDossierExports()),
            () -> assertEquals("https://rapports-autre.example.invalid",
                    config.getRapportsUrl())
        );
    }

    // ---------------------------------------------------------------
    // 4. Paramètre Java -D > variable d'environnement
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Un paramètre Java -D l'emporte sur la variable d'environnement")
    void parametreJavaPrioritaireSurEnvironnement() {

        // Arrange
        environnement.put("TASKFLOW_DONNEES", "depuis-env.properties");
        environnement.put("RAPPORTS_URL", "https://rapports-env.example.invalid");
        parametresJava.setProperty("taskflow.donnees", "depuis-java.properties");
        parametresJava.setProperty("rapports.url", "https://rapports-java.example.invalid");

        // Act
        Configuration config = Configuration.charger(environnement, parametresJava);

        // Assert
        assertAll(
            () -> assertEquals(Path.of("depuis-java.properties"),
                    config.getCheminDonnees()),
            () -> assertEquals("https://rapports-java.example.invalid",
                    config.getRapportsUrl())
        );
    }

    // ---------------------------------------------------------------
    // 5. Secret absent
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Une clé RAPPORTS_CLE absente est refusée avec un message clair")
    void refuserCleAbsente() {

        // Arrange
        environnement.remove("RAPPORTS_CLE");

        // Act
        IllegalArgumentException erreur = assertThrows(
            IllegalArgumentException.class,
            () -> Configuration.charger(environnement, parametresJava));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"),
            "Le message doit nommer RAPPORTS_CLE");
    }

    // ---------------------------------------------------------------
    // 6. Secret vide : refus, sans repli sur une source moins prioritaire
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Une clé RAPPORTS_CLE vide est refusée")
    void refuserCleVide() {

        // Arrange
        environnement.put("RAPPORTS_CLE", "");

        // Act
        IllegalArgumentException erreur = assertThrows(
            IllegalArgumentException.class,
            () -> Configuration.charger(environnement, parametresJava));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Une clé -D vide est refusée sans revenir à la variable d'environnement")
    void refuserCleVideSansRepli() {

        // Arrange : clé valide dans l'environnement, mais -D vide (prioritaire)
        parametresJava.setProperty("rapports.cle", "");

        // Act
        IllegalArgumentException erreur = assertThrows(
            IllegalArgumentException.class,
            () -> Configuration.charger(environnement, parametresJava));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    // ---------------------------------------------------------------
    // 7. Profil inconnu
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Un profil APP_ENV inconnu est refusé avec un message clair")
    void refuserProfilInconnu() {

        // Arrange
        environnement.put("APP_ENV", "staging");

        // Act
        IllegalArgumentException erreur = assertThrows(
            IllegalArgumentException.class,
            () -> Configuration.charger(environnement, parametresJava));

        // Assert
        assertTrue(erreur.getMessage().contains("APP_ENV"),
            "Le message doit nommer APP_ENV");
    }

    // ---------------------------------------------------------------
    // 8. Masquage de la clé
    // ---------------------------------------------------------------

    @Test
    @DisplayName("La clé est masquée : quatre premiers caractères suivis de ****")
    void masquerCle() {

        // Arrange
        String masqueAttendu = cleDeTest.substring(0, 4) + "****";

        // Act
        Configuration config = Configuration.charger(environnement, parametresJava);

        // Assert
        assertAll(
            () -> assertEquals(masqueAttendu, config.getCleMasquee()),
            () -> assertFalse(config.getCleMasquee().contains(cleDeTest),
                    "La clé complète ne doit jamais apparaître"),
            () -> assertFalse(config.toString().contains(cleDeTest),
                    "toString() ne doit pas exposer la clé")
        );
    }

    @Test
    @DisplayName("Une clé trop courte est refusée sans afficher sa valeur")
    void refuserCleTropCourte() {

        // Arrange
        String cleCourte = "k9x2";
        environnement.put("RAPPORTS_CLE", cleCourte);

        // Act
        IllegalArgumentException erreur = assertThrows(
            IllegalArgumentException.class,
            () -> Configuration.charger(environnement, parametresJava));

        // Assert
        assertAll(
            () -> assertTrue(erreur.getMessage().contains("RAPPORTS_CLE")),
            () -> assertFalse(erreur.getMessage().contains(cleCourte),
                    "Le message ne doit pas contenir la valeur de la clé")
        );
    }
}
