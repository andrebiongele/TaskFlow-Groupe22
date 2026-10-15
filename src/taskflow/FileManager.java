
package taskflow;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FileManager {

    private final Path chemin;

    // Constructeur
    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(
            chemin,
            "Le chemin du fichier est obligatoire."
        );
    }

    // US14 - Sauvegarder les tâches
    public void sauvegarder(List<Task> taches)
            throws IOException {

        throw new UnsupportedOperationException(
            "Sauvegarde non implémentée"
        );
    }

    // US13 - Recharger les tâches
    public List<Task> charger()
            throws IOException {

        throw new UnsupportedOperationException(
            "Chargement non implémenté"
        );
    }
}
