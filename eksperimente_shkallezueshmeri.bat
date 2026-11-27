@echo off
setlocal
cd /d "%~dp0"

REM Eksperimenti Large eshte i vecante; nuk ndryshon rezultatet Small/Medium.
where python >nul 2>nul
if errorlevel 1 (
  echo GABIM: Python nuk u gjet ne PATH.
  exit /b 1
)
where javac >nul 2>nul
if errorlevel 1 (
  echo GABIM: javac nuk u gjet ne PATH.
  exit /b 1
)

REM Rinderto dhe kontrollo klasat ekzistuese; out/ mund te mos ekzistoje.
call "%~dp0kompilo.bat"
if errorlevel 1 exit /b 1

javac -encoding UTF-8 -cp out -d out src\MatjeMemorieLarge.java
if errorlevel 1 (
  echo GABIM: Kompilimi i MatjeMemorieLarge deshtoi. Ekzekuto kompilo.bat se pari.
  exit /b 1
)

python scripts\gjenero_dataset.py large --seed 2026
if errorlevel 1 exit /b 1

if not exist rezultate mkdir rezultate
if not exist rezultate\large_pune mkdir rezultate\large_pune
if exist rezultate\large_matje.csv del rezultate\large_matje.csv
if exist rezultate\large_memorie.csv del rezultate\large_memorie.csv

REM Main eksperimente e shkruan rezultatin ne folderin aktual; e izolojme Large.
set "BAZA=%CD%"
pushd "rezultate\large_pune"
if errorlevel 1 exit /b 1
if not exist rezultate mkdir rezultate
if exist rezultate\faza7_matje.csv del rezultate\faza7_matje.csv

echo === LARGE: DIJKSTRA ME / PA NDALIM ===
java -Xmx2g -cp "%BAZA%\out" Main eksperimente rruge "%BAZA%\data\large" 40 2 5 2026
if errorlevel 1 (
  popd
  exit /b 1
)

echo === LARGE: CACHE SELEKTIV / NGA ZERO ===
java -Xmx2g -cp "%BAZA%\out" Main eksperimente cache "%BAZA%\data\large" 40 2 5 2026
if errorlevel 1 (
  popd
  exit /b 1
)
popd
move /Y rezultate\large_pune\rezultate\faza7_matje.csv rezultate\large_matje.csv >nul
if errorlevel 1 exit /b 1

echo === LARGE: MEMORIA JVM (KAMPIONIMI I HEAP-IT) ===
java -Xmx2g -cp out MatjeMemorieLarge data\large 40 2026 rezultate\large_memorie.csv
if errorlevel 1 exit /b 1

python scripts\permbledh_large.py
if errorlevel 1 exit /b 1

echo.
echo Eksperimentet Large perfunduan me sukses.
echo Matjet: rezultate\large_matje.csv
echo Memoria: rezultate\large_memorie.csv
echo Permbledhja: docs\rezultate\large_permbledhje.csv
endlocal
