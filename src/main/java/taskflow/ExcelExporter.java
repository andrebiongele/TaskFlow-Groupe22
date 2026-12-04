package taskflow;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ExcelExporter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ExcelExporter.class);

    private static final String NOM_FEUILLE = "Tâches";

    private static final String[] ENTETES = {
        "ID",
        "Titre",
        "Priorité",
        "Échéance",
        "Statut"
    };

    public void exporter(List<Task> taches, Path destination)
            throws IOException {

        Objects.requireNonNull(
                taches, "Liste de tâches obligatoire");

        Objects.requireNonNull(
                destination, "Destination obligatoire");

        if (destination.getFileName() == null ||
                !destination.getFileName().toString()
                    .toLowerCase(Locale.ROOT)
                    .endsWith(".xlsx")) {

            throw new IllegalArgumentException(
                    "Le fichier doit avoir l'extension .xlsx");
        }

        Path fichier = destination.toAbsolutePath();
        Path dossier = fichier.getParent();

        Path temporaire = Files.createTempFile(
                dossier, "taskflow-export-", ".tmp");

        try {

            try (Workbook workbook = new XSSFWorkbook();
                 OutputStream sortie =
                         Files.newOutputStream(temporaire)) {

                Sheet feuille = workbook.createSheet(NOM_FEUILLE);

                creerEntetes(feuille);

                CellStyle styleDate = creerStyleDate(workbook);

                remplirTaches(feuille, taches, styleDate);

                for (int i = 0; i < ENTETES.length; i++) {
                    feuille.autoSizeColumn(i);
                }

                workbook.write(sortie);
            }

            try {

                Files.move(
                        temporaire,
                        fichier,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporaire,
                        fichier,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temporaire);
        }

        LOGGER.info(
                "Export Excel reussi : {} tache(s)",
                taches.size()
        );
    }

    private void creerEntetes(Sheet feuille) {

        Row ligne = feuille.createRow(0);

        for (int i = 0; i < ENTETES.length; i++) {
            ligne.createCell(i).setCellValue(ENTETES[i]);
        }
    }

    private void remplirTaches(
            Sheet feuille,
            List<Task> taches,
            CellStyle styleDate) {

        int numeroLigne = 1;

        for (Task tache : taches) {

            Row ligne = feuille.createRow(numeroLigne++);

            ligne.createCell(0).setCellValue(tache.getId());

            ligne.createCell(1).setCellValue(tache.getTitre());

            ligne.createCell(2).setCellValue(
                    tache.getPriorite().name());

            Cell celluleDate = ligne.createCell(3);

            if (tache.getEcheance() != null) {

                celluleDate.setCellValue(tache.getEcheance());

                celluleDate.setCellStyle(styleDate);
            }

            ligne.createCell(4).setCellValue(
                    tache.getStatus().name());
        }
    }

    private CellStyle creerStyleDate(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        style.setDataFormat(
                workbook.createDataFormat()
                        .getFormat("yyyy-mm-dd")
        );

        return style;
    }
}