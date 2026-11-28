package taskflow;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class FileManager {

    private static final Logger LOG =
            LoggerFactory.getLogger(FileManager.class);

    private final Path chemin;

    public FileManager(Path chemin) {
        this.chemin = Objects.requireNonNull(chemin, "Chemin obligatoire");
    }

    // US14 : enregistrer les tâches dans un fichier .properties (UTF-8).
    public void sauvegarder(List<Task> taches) throws IOException {
        Objects.requireNonNull(taches, "Liste de tâches obligatoire");

        Properties props = new Properties();
        props.setProperty("task.count", Integer.toString(taches.size()));

        for (int i = 0; i < taches.size(); i++) {
            Task t = Objects.requireNonNull(taches.get(i), "Tâche nulle");
            String prefixe = "task." + (i + 1) + ".";

            props.setProperty(prefixe + "id", Integer.toString(t.getId()));
            props.setProperty(prefixe + "titre", t.getTitre());
            props.setProperty(prefixe + "priorite", t.getPriorite().name());
            props.setProperty(prefixe + "echeance",
                    t.getEcheance() == null ? "" : t.getEcheance().toString());
            props.setProperty(prefixe + "statut", t.getStatus().name());
        }

        // Fichier temporaire dans le même dossier pour ne pas tronquer
        // la sauvegarde précédente si l'écriture échoue.
        Path dossier = chemin.toAbsolutePath().getParent();
        Files.createDirectories(dossier);
        Path temporaire = Files.createTempFile(dossier, "taskflow-", ".tmp");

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

            LOG.info("Save successful");

        } finally {
            Files.deleteIfExists(temporaire);
        }
    }

    // US12 : fichier absent -> liste vide.
    // US03 : fichier illisible ou corrompu -> IOException, sans le modifier.
    public List<Task> charger() throws IOException {
        if (Files.notExists(chemin)) {
            
            LOG.info("No data file found, starting with empty task list");
            
            return new ArrayList<>();
        }

        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(
                chemin, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IllegalArgumentException e) {

            LOG.error("Corrupted data file", e);

            throw new IOException("Fichier de données corrompu.", e);
        }

        List<Task> taches = new ArrayList<>();
        Set<Integer> identifiants = new HashSet<>();

        try {
            String nombre = champObligatoire(props, "task.count");
            int count = Integer.parseInt(nombre.trim());

            if (count < 0) {
                throw new IllegalArgumentException("task.count négatif");
            }

            // Chaque tâche contient exactement cinq propriétés.
            if (props.size() != 1L + 5L * count) {
                throw new IllegalArgumentException(
                        "Nombre de propriétés incohérent avec task.count");
            }

            for (int i = 1; i <= count; i++) {
                String prefixe = "task." + i + ".";
                int id = Integer.parseInt(
                        champObligatoire(props, prefixe + "id").trim());
                String titre = champObligatoire(props, prefixe + "titre");
                Priorite priorite = Priorite.valueOf(
                        champObligatoire(props, prefixe + "priorite").trim());
                String dateTexte = champObligatoire(props, prefixe + "echeance");
                Status status = Status.valueOf(
                        champObligatoire(props, prefixe + "statut").trim());

                if (id <= 0 || !identifiants.add(id)) {
                    throw new IllegalArgumentException(
                            "Identifiant invalide ou dupliqué : " + id);
                }
                if (titre.isBlank()) {
                    throw new IllegalArgumentException("Titre vide : tâche " + id);
                }

                LocalDate echeance = dateTexte.isBlank()
                        ? null
                        : LocalDate.parse(dateTexte.trim());

                taches.add(new Task(id, titre, priorite, echeance, status));
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {

            LOG.error("Invalid data file", e);

            throw new IOException("Fichier de données invalide : " + e.getMessage(), e);
        }
        LOG.info("Successfully loaded {} tasks", taches.size());

        return taches;
    }

    private static String champObligatoire(Properties props, String cle) {
        String valeur = props.getProperty(cle);
        if (valeur == null) {
            throw new IllegalArgumentException("Clé manquante : " + cle);
        }
        return valeur;
    }
    public void exporterExcel(
            List<Task> taches,
            String nomFichier) throws IOException {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Taches");

        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Titre");
        header.createCell(2).setCellValue("Priorite");
        header.createCell(3).setCellValue("Echeance");
        header.createCell(4).setCellValue("Statut");

        for (int i = 0; i < taches.size(); i++) {

           Task t = taches.get(i);

            Row row = sheet.createRow(i + 1);

            row.createCell(0).setCellValue(t.getId());
            row.createCell(1).setCellValue(t.getTitre());
            row.createCell(2).setCellValue(
                    t.getPriorite().toString());

            row.createCell(3).setCellValue(
                    t.getEcheance() == null
                    ? ""
                    : t.getEcheance().toString());

            row.createCell(4).setCellValue(
                    t.getStatus().toString());
        }

        try (FileOutputStream out =
                new FileOutputStream(nomFichier)) {

            workbook.write(out);

            LOG.info(
                "Excel export successful: {}",
                nomFichier);

        } finally {

            workbook.close();
        }
    }
}

