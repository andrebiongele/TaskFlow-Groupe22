#!/usr/bin/env bash

set -eu

# B2 - Verifier la presence de la cle du service de rapports
if [ -z "${RAPPORTS_CLE:-}" ]; then
    echo "Erreur : RAPPORTS_CLE est obligatoire." >&2
    exit 1
fi

export RAPPORTS_CLE

# Isolation de l'environnement de verification
export APP_ENV=test
export TASKFLOW_DONNEES="data/tasks.properties"
export TASKFLOW_EXPORTS="."

# 1. Identifier la racine du projet
projet="$(cd "$(dirname "$0")/.." && pwd)"

# 2. Creer un environnement temporaire
travail=$(mktemp -d)

# Nettoyer les fichiers temporaires a la fin
trap 'rm -rf "$travail"' EXIT

# 3. Compiler TaskFlow
echo "Construction de TaskFlow avec Maven Wrapper..."

(
    cd "$projet"
    ./mvnw clean package
)

jar="$projet/target/taskflow-1.2.0-SNAPSHOT.jar"

# Compteurs
reussis=0
echoues=0

# 4. Parcourir tous les scenarios historiques
for scenario in "$projet"/verification/scenarios/0[1-8]-*.txt
do
    nom=$(basename "$scenario")

    echo "Exécution : $nom"

    # Chaque scenario possede son propre environnement
    dossier="$travail/${nom%.txt}"

    mkdir -p "$dossier/data"

    # Preparer les donnees du scenario de rechargement
    if [ "$nom" = "07-rechargement.txt" ]; then
        cp "$projet/verification/donnees/tasks-v1.0.0.properties" \
           "$dossier/data/tasks.properties"
    fi

    # 5. Construire la reference attendue pour MP3
    # Les references historiques restent intactes.
    # Les options Excel et rapport sont ajoutees au menu attendu.

    awk '
        $0 == "0. Quitter" {
            print "8. Exporter les tâches vers Excel"
            print "9. Générer le rapport quotidien"
        }
        {
            print
        }
    ' "$projet/verification/references/$nom" \
        > "$dossier/reference-mp3.txt"

    # 6. Executer et comparer avec la reference adaptee
        if (
        cd "$dossier"

        java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar "$jar" < "$scenario" > sortie.txt 2>&1

    ) && diff --strip-trailing-cr -u \
        "$dossier/reference-mp3.txt" \
        "$dossier/sortie.txt"
    then
        echo "REUSSI : $nom"
        reussis=$((reussis + 1))
    else
        echo "ECHEC : $nom"
        echoues=$((echoues + 1))
    fi

    echo ""
done

# 7. Afficher le bilan
echo "========== BILAN =========="
echo "Scénarios réussis : $reussis"
echo "Scénarios échoués : $echoues"
echo "==========================="

if [ "$echoues" -ne 0 ]; then
    exit 1
fi

exit 0