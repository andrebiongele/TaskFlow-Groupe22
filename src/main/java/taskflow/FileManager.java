package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

public class FileManager {

    private static final Logger LOGGER =
        LoggerFactory.getLogger(FileManager.class);

    private final Path chemin;
    private final TaskPropertiesCodec codec;

    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(chemin, "Chemin obligatoire");
        this.codec = new TaskPropertiesCodec();
    }

    // US14 : enregistrer les tâches dans un fichier .properties (UTF-8).
    public void sauvegarder(List<Task> taches) throws IOException {
        Objects.requireNonNull(taches, "Liste de tâches obligatoire");

        Properties props = codec.encoder(taches);

        // Fichier temporaire dans le même dossier pour ne pas tronquer
        // la sauvegarde précédente si l'écriture échoue.
        Path dossier = chemin.toAbsolutePath().getParent();
        Files.createDirectories(dossier);

        Path temporaire =
                Files.createTempFile(dossier, "taskflow-", ".tmp");

        try {
            try (Writer writer = Files.newBufferedWriter(
                    temporaire, StandardCharsets.UTF_8)) {
                props.store(writer, "Donnees TaskFlow");
            }

            try {
                Files.move(temporaire, chemin,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, chemin,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }

        LOGGER.info("Sauvegarde reussie : {} tache(s)",
                taches.size());

    }

    // US12 : fichier absent -> liste vide.
    // US03 : fichier illisible ou corrompu -> IOException, sans le modifier.
    public List<Task> charger() throws IOException {
        if (Files.notExists(chemin)) {
            return new ArrayList<>();
        }

        Properties props = new Properties();

        try (Reader reader = Files.newBufferedReader(
                chemin, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IllegalArgumentException e) {
            throw new IOException("Fichier de données corrompu.", e);
        }

        try {
            return codec.decoder(props);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IOException(
                    "Fichier de données invalide : " + e.getMessage(), e);
        }
    }
}