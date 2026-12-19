package taskflow;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelExporterTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("L'export Excel conserve les données des tâches")
    void exporterTaches() throws IOException {

        // Arrange
        ExcelExporter exporter = new ExcelExporter();
        Path fichier = dossierTemporaire.resolve("tasks.xlsx");

        LocalDate date = LocalDate.of(2026, 12, 20);

        Task premiere = new Task(
            1,
            "Réviser Docker",
            Priorite.ELEVEE,
            date,
            Status.TERMINEE
        );

        Task deuxieme = new Task(
            2,
            "Réviser Git",
            Priorite.NORMALE,
            null,
            Status.A_FAIRE
        );

        // Act
        exporter.exporter(
            List.of(premiere, deuxieme), fichier
        );

        // Assert
        assertTrue(Files.exists(fichier));

        try (Workbook classeur =
                WorkbookFactory.create(fichier.toFile())) {

            Sheet feuille = classeur.getSheet("Tâches");
            assertNotNull(feuille);

            Row entetes = feuille.getRow(0);
            Row ligne1 = feuille.getRow(1);
            Row ligne2 = feuille.getRow(2);

            assertAll(
                () -> assertEquals(
                    3, feuille.getPhysicalNumberOfRows()
                ),
                () -> assertEquals(
                    "ID", entetes.getCell(0).getStringCellValue()
                ),
                () -> assertEquals(
                    "Titre", entetes.getCell(1).getStringCellValue()
                ),
                () -> assertEquals(
                    "Priorité", entetes.getCell(2).getStringCellValue()
                ),
                () -> assertEquals(
                    "Échéance", entetes.getCell(3).getStringCellValue()
                ),
                () -> assertEquals(
                    "Statut", entetes.getCell(4).getStringCellValue()
                ),
                () -> assertEquals(
                    1.0, ligne1.getCell(0).getNumericCellValue()
                ),
                () -> assertEquals(
                    "Réviser Docker",
                    ligne1.getCell(1).getStringCellValue()
                ),
                () -> assertEquals(
                    "ELEVEE",
                    ligne1.getCell(2).getStringCellValue()
                ),
                () -> assertEquals(
                    date,
                    ligne1.getCell(3)
                        .getLocalDateTimeCellValue()
                        .toLocalDate()
                ),
                () -> assertEquals(
                    "TERMINEE",
                    ligne1.getCell(4).getStringCellValue()
                ),
                () -> assertEquals(
                    2.0, ligne2.getCell(0).getNumericCellValue()
                ),
                () -> assertEquals(
                    "Réviser Git",
                    ligne2.getCell(1).getStringCellValue()
                ),
                () -> assertEquals(
                    "NORMALE",
                    ligne2.getCell(2).getStringCellValue()
                ),
                () -> assertNull(
                    ligne2.getCell(
                        3, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL
                    )
                ),
                () -> assertEquals(
                    "A_FAIRE",
                    ligne2.getCell(4).getStringCellValue()
                )
            );
        }
    }

    @Test
    @DisplayName("Une liste vide produit un classeur avec seulement les en-têtes")
    void exporterListeVide() throws IOException {

        // Arrange
        ExcelExporter exporter = new ExcelExporter();
        Path fichier = dossierTemporaire.resolve("vide.xlsx");

        // Act
        exporter.exporter(List.of(), fichier);

        // Assert
        try (Workbook classeur =
                WorkbookFactory.create(fichier.toFile())) {

            Sheet feuille = classeur.getSheet("Tâches");

            assertNotNull(feuille);
            assertEquals(1, feuille.getPhysicalNumberOfRows());
            assertEquals(5, feuille.getRow(0).getPhysicalNumberOfCells());
        }
    }

    @Test
    @DisplayName("Une extension différente de xlsx est refusée")
    void refuserExtensionInvalide() {

        // Arrange
        ExcelExporter exporter = new ExcelExporter();
        Path fichier = dossierTemporaire.resolve("rapport.pdf");

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () ->
            exporter.exporter(List.of(), fichier)
        );

        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Une destination inaccessible provoque une IOException")
    void refuserDestinationInaccessible() {

        // Arrange
        ExcelExporter exporter = new ExcelExporter();

        Path fichier = dossierTemporaire.resolve(
            "dossier-inexistant/tasks.xlsx"
        );

        // Act et Assert
        assertThrows(IOException.class, () ->
            exporter.exporter(List.of(), fichier)
        );

        assertFalse(Files.exists(fichier));
    }
}