@echo off
setlocal

REM B2 - Verifier la presence de la cle du service de rapports
if not defined RAPPORTS_CLE (
    echo Erreur : RAPPORTS_CLE est obligatoire.
    exit /b 1
)

REM Isolation de l'environnement de verification
set "APP_ENV=test"
set "TASKFLOW_DONNEES=data/tasks.properties"
set "TASKFLOW_EXPORTS=."

cd /d "%~dp0\.."

echo ===== Verification du Fat JAR =====

if not exist target\taskflow-1.2.0-SNAPSHOT.jar (
    echo ERREUR : JAR introuvable.
    exit /b 1
)

if exist verification\fatjar-test (
    rmdir /s /q verification\fatjar-test
)

mkdir verification\fatjar-test

copy target\taskflow-1.2.0-SNAPSHOT.jar verification\fatjar-test\ > nul

pushd verification\fatjar-test

java -jar taskflow-1.2.0-SNAPSHOT.jar

if errorlevel 1 (
    echo ECHEC DU TEST
    popd
    exit /b 1
)

popd

echo TEST REUSSI
pause
