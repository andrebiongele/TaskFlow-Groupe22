import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class VerifierExcel {

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws Exception {

        try (Workbook classeur = new XSSFWorkbook(
                Files.newInputStream(Path.of(args[0])))) {

            Sheet feuille = classeur.getSheet("Tâches");

            verifier(feuille != null, "Feuille absente");
            verifier(feuille.getPhysicalNumberOfRows() == 3,
                    "Nombre de lignes incorrect");

            String[] entetes = {
                "ID", "Titre", "Priorité", "Échéance", "Statut"
            };

            for (int i = 0; i < entetes.length; i++) {
                verifier(
                    feuille.getRow(0).getCell(i)
                        .getStringCellValue().equals(entetes[i]),
                    "En-tête incorrect : " + i
                );
            }

            Row tache1 = feuille.getRow(1);
            Row tache2 = feuille.getRow(2);

            verifier(tache1.getCell(0).getNumericCellValue() == 1,
                    "ID incorrect");

            verifier(tache1.getCell(1).getStringCellValue()
                    .equals("Verifier le serveur"), "Titre incorrect");

            verifier(tache1.getCell(2).getStringCellValue()
                    .equals("ELEVEE"), "Priorité incorrecte");

            verifier(DateUtil.isCellDateFormatted(tache1.getCell(3)),
                    "La date doit être une véritable date Excel");

            verifier(tache1.getCell(3).getLocalDateTimeCellValue()
                    .toLocalDate().equals(LocalDate.of(2026, 12, 15)),
                    "Date incorrecte");

            verifier(tache1.getCell(4).getStringCellValue()
                    .equals("TERMINEE"), "Statut incorrect");

            verifier(tache2.getCell(0).getNumericCellValue() == 2,
                    "Deuxième ID incorrect");

            verifier(tache2.getCell(1).getStringCellValue()
                    .equals("Mettre a jour la documentation"),
                    "Deuxième titre incorrect");

            verifier(tache2.getCell(2).getStringCellValue()
                    .equals("NORMALE"), "Deuxième priorité incorrecte");

            verifier(tache2.getCell(
                    3, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL
                    ) == null, "L'échéance doit être vide");

            verifier(tache2.getCell(4).getStringCellValue()
                    .equals("A_FAIRE"), "Deuxième statut incorrect");

            System.out.println("REUSSI : contenu des deux tâches");
        }

        try (Workbook classeur = new XSSFWorkbook(
                Files.newInputStream(Path.of(args[1])))) {

            Sheet feuille = classeur.getSheet("Tâches");

            verifier(feuille != null, "Feuille absente");

            verifier(feuille.getPhysicalNumberOfRows() == 1,
                    "Le fichier vide doit contenir uniquement les en-têtes");

            verifier(feuille.getRow(0).getPhysicalNumberOfCells() == 5,
                    "Nombre de colonnes incorrect");

            System.out.println("REUSSI : export d'une liste vide");
        }

        System.out.println("Tous les tests Excel ont réussi.");
    }
}