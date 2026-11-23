@echo off
setlocal
cd /d "%~dp0"
call "%~dp0kompilo.bat"
if errorlevel 1 exit /b 1
echo === TestFaza1 ===
java -cp out TestFaza1
if errorlevel 1 exit /b 1
echo === TestFaza2 ===
java -cp out TestFaza2
if errorlevel 1 exit /b 1
echo === TestFaza3 ===
java -cp out TestFaza3
if errorlevel 1 exit /b 1
echo === TestFaza4 ===
java -cp out TestFaza4
if errorlevel 1 exit /b 1
echo === TestFaza5 ===
java -cp out TestFaza5
if errorlevel 1 exit /b 1
echo === TestFaza6 ===
java -cp out TestFaza6
if errorlevel 1 exit /b 1
echo === TestFaza7 ===
java -cp out TestFaza7
if errorlevel 1 exit /b 1
echo === TestIntegrimFinal ===
java -cp out TestIntegrimFinal
if errorlevel 1 exit /b 1
echo === TestCivilizationScore ===
java -cp out TestCivilizationScore
if errorlevel 1 exit /b 1
echo === TestMisioneJashtme ===
java -cp out TestMisioneJashtme
if errorlevel 1 exit /b 1
echo === TestNgjarjeKohore ===
java -cp out TestNgjarjeKohore
if errorlevel 1 exit /b 1
echo === TestSimulimEkzekutimi ===
java -cp out TestSimulimEkzekutimi
if errorlevel 1 exit /b 1
echo === TestPasiguriMisioneve ===
java -cp out TestPasiguriMisioneve
if errorlevel 1 exit /b 1
echo === TestPergatitjeDemonstrimi ===
java -cp out TestPergatitjeDemonstrimi
if errorlevel 1 exit /b 1
echo === TestFaza11 ===
java -cp out TestFaza11
if errorlevel 1 exit /b 1
echo === Testet Python ===
python scripts\testo_gjenerim.py
if errorlevel 1 exit /b 1
echo TE GJITHA TESTET PERFUNDUAN ME SUKSES.
endlocal
