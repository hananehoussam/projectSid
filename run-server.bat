@echo off
chcp 65001 > nul
echo =========================================================
echo   LANCEMENT DU SERVEUR TRUSTPAY RMI (SQLITE ET BARIDIMOB)
echo =========================================================
java -cp "bin;lib\sqlite-jdbc.jar" server.BanqueServer
pause
