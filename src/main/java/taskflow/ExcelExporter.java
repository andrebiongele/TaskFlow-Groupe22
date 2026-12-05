package taskflow;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ExcelExporter {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelExporter.class);
    private static final List<String> ENTETES =
            List.of("ID", "Titre", "Priorité", "Échéance", "Statut");

    public void exporter(List<Task> taches, Path destination) throws IOException {
        Objects.requireNonNull(taches, "Liste de tâches obligatoire");
        Objects.requireNonNull(destination, "Destination obligatoire");
        Path nom = destination.getFileName();
        if (nom == null || !nom.toString().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new IllegalArgumentException("Le fichier doit avoir l'extension .xlsx");
        }

        Path fichier = destination.toAbsolutePath();
        // Écrire le classeur en entier avant de remplacer un export existant.
        Path temporaire = Files.createTempFile(fichier.getParent(), "taskflow-export-", ".tmp");
        try {
            ecrireClasseur(taches, temporaire);
            try {
                Files.move(temporaire, fichier, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }

        LOGGER.info("Export Excel reussi : {} tache(s)", taches.size());
    }

    private void ecrireClasseur(List<Task> taches, Path fichier) throws IOException {
        try (XSSFWorkbook classeur = new XSSFWorkbook();
             OutputStream sortie = Files.newOutputStream(fichier)) {
            Sheet feuille = classeur.createSheet("Tâches");

            Font policeEntetes = classeur.createFont();
            policeEntetes.setBold(true);
            CellStyle styleEntetes = classeur.createCellStyle();
            styleEntetes.setFont(policeEntetes);

            Row entetes = feuille.createRow(0);
            for (int colonne = 0; colonne < ENTETES.size(); colonne++) {
                Cell cellule = entetes.createCell(colonne);
                cellule.setCellValue(ENTETES.get(colonne));
                cellule.setCellStyle(styleEntetes);
            }

            CellStyle styleDate = classeur.createCellStyle();
            styleDate.setDataFormat(classeur.createDataFormat().getFormat("yyyy-mm-dd"));

            int numeroLigne = 1;
            for (Task tache : taches) {
                Row ligne = feuille.createRow(numeroLigne++);
                ligne.createCell(0).setCellValue(tache.getId());
                ligne.createCell(1).setCellValue(tache.getTitre());
                ligne.createCell(2).setCellValue(tache.getPriorite().name());
                LocalDate echeance = tache.getEcheance();
                if (echeance != null) {
                    Cell celluleDate = ligne.createCell(3);
                    celluleDate.setCellValue(echeance);
                    celluleDate.setCellStyle(styleDate);
                }
                ligne.createCell(4).setCellValue(tache.getStatus().name());
            }

            feuille.createFreezePane(0, 1);
            if (!taches.isEmpty()) {
                feuille.setAutoFilter(new CellRangeAddress(0, numeroLigne - 1, 0, ENTETES.size() - 1));
            }
            for (int colonne = 0; colonne < ENTETES.size(); colonne++) {
                feuille.autoSizeColumn(colonne);
            }
            classeur.write(sortie);
        }
    }
}
