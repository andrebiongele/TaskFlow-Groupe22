package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

public final class Configuration {

    private final String environnement;
    private final Path cheminDonnees;
    private final Path dossierExports;
    private final String rapportsUrl;
    private final String cleMasquee;

    private Configuration(String environnement,
                          Path cheminDonnees,
                          Path dossierExports,
                          String rapportsUrl,
                          String cleMasquee) {

        this.environnement = environnement;
        this.cheminDonnees = cheminDonnees;
        this.dossierExports = dossierExports;
        this.rapportsUrl = rapportsUrl;
        this.cleMasquee = cleMasquee;
    }

    // Charge la configuration selon l'environnement choisi
    public static Configuration charger(
            Map<String, String> environnement,
            Properties parametresJava) {

        String profil = environnement.getOrDefault("APP_ENV", "dev");

        if (!profil.equals("dev")
                && !profil.equals("test")
                && !profil.equals("prod")) {
            throw new IllegalArgumentException(
                "APP_ENV invalide. Utilisez dev, test ou prod.");
        }

        // Chargement des paramètres communs puis du profil
        Properties proprietes = new Properties();

        chargerFichier(proprietes, "application.properties");
        chargerFichier(proprietes,
                "application-" + profil + ".properties");

        String donnees = lireParametre(
                "taskflow.donnees", "TASKFLOW_DONNEES",
                environnement, parametresJava, proprietes);

        String exports = lireParametre(
                "taskflow.exports", "TASKFLOW_EXPORTS",
                environnement, parametresJava, proprietes);

        String url = lireParametre(
                "rapports.url", "RAPPORTS_URL",
                environnement, parametresJava, proprietes);

        // La clé secrète provient uniquement des paramètres
        // Java ou des variables d'environnement
        String cle = parametresJava.getProperty(
                "rapports.cle", environnement.get("RAPPORTS_CLE"));

        if (cle == null || cle.isBlank() || cle.length() < 5) {
            throw new IllegalArgumentException(
                "RAPPORTS_CLE est obligatoire et doit contenir "
                + "au moins 5 caractères.");
        }

        String cleMasquee = cle.substring(0, 4) + "****";

        return new Configuration(
                profil,
                Path.of(donnees),
                Path.of(exports),
                url,
                cleMasquee);
    }

    // Lecture des fichiers de configuration depuis les ressources
    private static void chargerFichier(Properties proprietes,
                                       String nomFichier) {

        try (InputStream fichier = Configuration.class
                .getResourceAsStream("/" + nomFichier)) {

            if (fichier == null) {
                throw new IllegalStateException(
                    "Fichier de configuration introuvable : "
                    + nomFichier);
            }

            proprietes.load(fichier);

        } catch (IOException e) {
            throw new IllegalStateException(
                "Impossible de lire le fichier : " + nomFichier, e);
        }
    }

    // Applique l'ordre de priorité des paramètres
    private static String lireParametre(
            String cle,
            String variable,
            Map<String, String> environnement,
            Properties parametresJava,
            Properties proprietes) {

        String valeur = parametresJava.getProperty(cle);

        if (valeur == null) {
            valeur = environnement.get(variable);
        }

        if (valeur == null) {
            valeur = proprietes.getProperty(cle);
        }

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                "Paramètre manquant ou vide : " + variable);
        }

        return valeur;
    }

    public String getEnvironnement() {
        return environnement;
    }

    public Path getCheminDonnees() {
        return cheminDonnees;
    }

    public Path getDossierExports() {
        return dossierExports;
    }

    public String getRapportsUrl() {
        return rapportsUrl;
    }

    public String getCleMasquee() {
        return cleMasquee;
    }
}