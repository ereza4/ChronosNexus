@echo off
setlocal
cd /d "%~dp0"
if /i "%~1"=="algoritme" goto pergatit
if /i "%~1"=="large" goto pergatit
if "%~1"=="" goto ndihme
if /i "%~1"=="--help" goto ndihme
echo GABIM: Komande e panjohur: %~1
exit /b 1

:ndihme
echo Perdor: eksperimente.bat algoritme ^| large
echo algoritme - krahasimet Small/Medium dhe Test5
echo large - krahasimet e rrugeve, cache dhe memories Large
exit /b 0

:pergatit
if not "%~2"=="" (
  echo GABIM: Pritet vetem nje komande.
  exit /b 1
)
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
call "%~dp0kompilo.bat"
if errorlevel 1 exit /b 1
if /i "%~1"=="large" goto large

:algoritme
python scripts\gjenero_dataset.py small --seed 2026
if errorlevel 1 exit /b 1
python scripts\gjenero_dataset.py medium --seed 2026
if errorlevel 1 exit /b 1
if exist rezultate\faza7_matje.csv del rezultate\faza7_matje.csv
if exist rezultate\statistika_kerkimi.csv del rezultate\statistika_kerkimi.csv
java -Xmx2g -cp out Main eksperimente rruge data\small 80 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente rruge data\medium 100 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente knapsack data\small 500 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente knapsack data\medium 1500 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente cache data\small 80 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente cache data\medium 100 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente integrim data\test5 1 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Main eksperimente integrim data\small 1 2 5 2026
if errorlevel 1 exit /b 1
python scripts\grafike_faza7.py
if errorlevel 1 (
  echo Gabim ne krijimin e grafikeve. Komanda: python -m pip install matplotlib
  exit /b 1
)
echo Matjet: rezultate\faza7_matje.csv
echo Grafikët: docs\grafike\
echo Permbledhja: docs\rezultate\faza7_permbledhje.csv
exit /b 0

:large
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
java -Xmx2g -cp out Main matje-memorie data\large 40 2026 rezultate\large_memorie.csv
if errorlevel 1 exit /b 1

python scripts\permbledh_large.py
if errorlevel 1 exit /b 1

echo.
echo Eksperimentet Large perfunduan me sukses.
echo Matjet: rezultate\large_matje.csv
echo Memoria: rezultate\large_memorie.csv
echo Permbledhja: docs\rezultate\large_permbledhje.csv
exit /b 0
