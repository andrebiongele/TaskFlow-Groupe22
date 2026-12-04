
#!/usr/bin/env bash

set -eu

# 1. Identifier la racine du projet
projet="$(cd "$(dirname "$0")/.." && pwd)"

# 2. Créer un environnement temporaire
travail=$(mktemp -d)

# Nettoyer les fichiers temporaires à la fin
trap 'rm -rf "$travail"' EXIT

mkdir -p "$travail/classes"

# 3. Compiler TaskFlow
echo "Construction de TaskFlow avec Maven Wrapper..."

(
    cd "$projet"
    ./mvnw clean package
)

jar="$projet/target/taskflow-1.1.0-SNAPSHOT.jar"

# Compteurs
reussis=0
echoues=0

# 4. Parcourir tous les scénarios
for scenario in "$projet"/verification/scenarios/*.txt
do
    nom=$(basename "$scenario")

    echo "Exécution : $nom"

    # Chaque scénario possède son propre environnement
    dossier="$travail/${nom%.txt}"
    mkdir -p "$dossier/data"

    # Préparer les données du scénario de rechargement
    if [ "$nom" = "07-rechargement.txt" ]; then
        cp "$projet/verification/donnees/tasks-v1.0.0.properties" \
           "$dossier/data/tasks.properties"
    fi

    # 5. Exécuter et comparer avec la référence
    if (
        cd "$dossier"
        java -cp "$jar:$projet/target/dependency/*" taskflow.Main \
            < "$scenario" > sortie.txt 2>&1
    ) && diff -u \
        "$projet/verification/references/$nom" \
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

# 6. Afficher le bilan
echo "========== BILAN =========="
echo "Scénarios réussis : $reussis"
echo "Scénarios échoués : $echoues"
echo "==========================="

if [ "$echoues" -ne 0 ]; then
    exit 1
fi

exit 0
