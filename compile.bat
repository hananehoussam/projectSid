@echo off
chcp 65001 > nul
echo =========================================================
echo   COMPILATION DU PROJET TRUSTPAY - BANQUE ET BARIDIMOB
echo =========================================================

if not exist bin (
    mkdir bin
)

echo Compilation des sources Java TrustPay...
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar;bin" -d bin src\model\*.java src\database\*.java src\dao\*.java src\rmi\*.java src\server\*.java src\client\*.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCES] Compilation terminee avec succes !
) else (
    echo [ERREUR] Echec de la compilation.
)
pause
