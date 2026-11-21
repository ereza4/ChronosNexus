@echo off
setlocal
cd /d "%~dp0"
REM Regresioni i plote nga Fazat 1-7 dhe Main i integruar.
call "%~dp0testo_integrim_final.bat"
if errorlevel 1 exit /b 1

echo.
echo === TESTET E CIVILIZATION SCORE ===
javac -encoding UTF-8 -cp out -d out tests\TestCivilizationScore.java
if errorlevel 1 exit /b 1
java -cp out TestCivilizationScore
if errorlevel 1 exit /b 1

REM Integrimi shkruan edhe kolonat e score-it ne CSV.
findstr /C:"scorePlani" "rezultate\integrim_final.csv" >nul
if errorlevel 1 (
    echo GABIM: Mungon scorePlani ne CSV.
    exit /b 1
)
echo.
echo TESTIMI I CIVILIZATION SCORE PERFUNDOI ME SUKSES.
endlocal
