@echo off
setlocal
cd /d "%~dp0"
call "%~dp0kompilo.bat"
if errorlevel 1 exit /b 1
echo === TestGraf ===
java -cp out TestGraf
if errorlevel 1 exit /b 1
echo === TestRruge ===
java -cp out TestRruge
if errorlevel 1 exit /b 1
echo === TestInfrastrukture ===
java -cp out TestInfrastrukture
if errorlevel 1 exit /b 1
echo === TestResurse ===
java -cp out TestResurse
if errorlevel 1 exit /b 1
echo === TestMisione ===
java -cp out TestMisione
if errorlevel 1 exit /b 1
echo === TestRiplanifikim ===
java -cp out TestRiplanifikim
if errorlevel 1 exit /b 1
echo === TestEksperimente ===
java -cp out TestEksperimente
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
echo === TestVendndodhje ===
java -cp out TestVendndodhje
if errorlevel 1 exit /b 1
echo === TestMetaOptimizues ===
java -cp out TestMetaOptimizues
if errorlevel 1 exit /b 1
echo === Testet Python ===
python scripts\testo_gjenerim.py
if errorlevel 1 exit /b 1
echo === Testet Python te raportit perfundimtar ===
python scripts\testo_raport_perfundimtar.py
if errorlevel 1 exit /b 1
echo === Testet Python te profilizimit ===
python scripts\testo_profilizim.py
if errorlevel 1 exit /b 1
echo TE GJITHA TESTET PERFUNDUAN ME SUKSES.
endlocal
