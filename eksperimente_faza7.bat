@echo off
setlocal
cd /d "%~dp0"
call "%~dp0testo_faza7.bat"
if errorlevel 1 exit /b 1
python scripts\gjenero_dataset.py small --seed 2026
if errorlevel 1 exit /b 1
python scripts\gjenero_dataset.py medium --seed 2026
if errorlevel 1 exit /b 1
if exist rezultate\faza7_matje.csv del rezultate\faza7_matje.csv
java -Xmx2g -cp out Faza7Main rruge data\small 80 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main rruge data\medium 100 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main knapsack data\small 500 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main knapsack data\medium 1500 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main cache data\small 80 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main cache data\medium 100 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main integrim data\test5 1 2 5 2026
if errorlevel 1 exit /b 1
java -Xmx2g -cp out Faza7Main integrim data\small 1 2 5 2026
if errorlevel 1 exit /b 1
python scripts\grafike_faza7.py
if errorlevel 1 (
  echo Gabim ne krijimin e grafikeve. Komanda: python -m pip install matplotlib
  exit /b 1
)
echo Matjet: rezultate\faza7_matje.csv
echo Grafikët: docs\grafike\
echo Permbledhja: docs\rezultate\faza7_permbledhje.csv
endlocal
