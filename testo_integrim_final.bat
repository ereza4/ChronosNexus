@echo off
setlocal
cd /d "%~dp0"

REM Regresioni ekzistues perfshin te gjitha fazat 1-7 (Java dhe Python).
call "%~dp0testo_faza7.bat"
if errorlevel 1 exit /b 1

REM Main.java duhet rikompiluar shprehimisht pas cdo ndryshimi.
javac -encoding UTF-8 -cp out -d out src\Main.java tests\TestIntegrimFinal.java
if errorlevel 1 exit /b 1

echo.
echo === TESTET E INTEGRIMIT FINAL ===
java -cp out TestIntegrimFinal
if errorlevel 1 exit /b 1

echo.
echo === EKZEKUTIMI I MAIN TE INTEGRUAR ===
java -cp out Main data\test5 7 2 100 demo
if errorlevel 1 exit /b 1

echo.
echo INTEGRIMI FINAL PERFUNDOI ME SUKSES.
endlocal
