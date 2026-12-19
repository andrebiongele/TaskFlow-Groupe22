#!/usr/bin/env bash

set -eu

# B2 - Verifier la presence de la cle du service de rapports
if [ -z "${RAPPORTS_CLE:-}" ]; then
    echo "Erreur : RAPPORTS_CLE est obligatoire." >&2
    exit 1
fi

export RAPPORTS_CLE

projet="$(cd "$(dirname "$0")/.." && pwd)"

travail=$(mktemp -d)

trap 'rm -rf "$travail"' EXIT

jar="$projet/target/taskflow-1.2.0-SNAPSHOT.jar"

classpath="$jar"

mkdir -p "$travail/avec-taches/data"
mkdir -p "$travail/sans-taches/data"

# Charger les donnees historiques
cp "$projet/verification/donnees/tasks-v1.0.0.properties" \
   "$travail/avec-taches/data/tasks.properties"

# Tester les differentes destinations
(
    cd "$travail/avec-taches"

    printf '8\n\n8\nrapport.xlsx\n8\nrapport.pdf\n8\n/annuler\n8\ndossier-inexistant/rapport.xlsx\n0\n' |
        java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar "$jar" > sortie.txt 2>&1
)

# Verifier les fichiers produits
test -f "$travail/avec-taches/tasks.xlsx"
test -f "$travail/avec-taches/rapport.xlsx"
test ! -e "$travail/avec-taches/rapport.pdf"
test ! -e "$travail/avec-taches/dossier-inexistant"

echo "REUSSI : destinations et extensions"

# Verifier la journalisation
journal="$travail/avec-taches/logs/taskflow.log"

test "$(grep -c 'INFO.*Export Excel reussi : 2 tache(s)' "$journal")" -eq 2

grep -q "WARN.*Destination ou parametre d'export Excel invalide" "$journal"

grep -q "ERROR.*Echec de l'export Excel" "$journal"

grep -q "INFO.*Arret normal de TaskFlow" "$journal"

echo "REUSSI : journalisation INFO, WARN et ERROR"

# Verifier les messages utilisateur
grep -q "Export Excel effectué avec succès : tasks.xlsx" \
    "$travail/avec-taches/sortie.txt"

grep -q "Export Excel effectué avec succès : rapport.xlsx" \
    "$travail/avec-taches/sortie.txt"

grep -q "Le fichier doit avoir l'extension .xlsx" \
    "$travail/avec-taches/sortie.txt"

grep -q "Au revoir !" "$travail/avec-taches/sortie.txt"

echo "REUSSI : interaction utilisateur"

# Verifier que la persistance reste intacte
diff -u \
    "$projet/verification/donnees/tasks-v1.0.0.properties" \
    "$travail/avec-taches/data/tasks.properties"

echo "REUSSI : conservation des donnees"

# Exporter une liste vide
(
    cd "$travail/sans-taches"

    printf '8\nvide.xlsx\n0\n' |
        java -jar "$jar"> sortie.txt 2>&1
)

test -f "$travail/sans-taches/vide.xlsx"

# Verifier le contenu reel des classeurs
(
    cd "$travail"

    java -cp "$classpath" \
        "$projet/verification/VerifierExcel.java" \
        "$travail/avec-taches/tasks.xlsx" \
        "$travail/sans-taches/vide.xlsx"

    java -cp "$classpath" \
        "$projet/verification/VerifierExcel.java" \
        "$travail/avec-taches/rapport.xlsx" \
        "$travail/sans-taches/vide.xlsx"
)

echo "=================================="
echo "Tous les tests d'export ont reussi."
echo "=================================="