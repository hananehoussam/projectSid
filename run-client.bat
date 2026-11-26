@echo off
chcp 65001 > nul
echo =========================================================
echo   LANCEMENT DU CLIENT TRUSTPAY (SWING ET RIP BARIDIMOB)
echo =========================================================
java -cp "bin;lib\sqlite-jdbc.jar" client.BanqueClientApp
pause
