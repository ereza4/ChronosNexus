@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\*.java src\graf\*.java src\algoritme\*.java src\*.java tests\*.java
if errorlevel 1 exit /b 1
java -cp out TestPasiguriMisioneve
if errorlevel 1 exit /b 1
java -cp out TestSimulimEkzekutimi
if errorlevel 1 exit /b 1
java -cp out TestNgjarjeKohore
if errorlevel 1 exit /b 1
java -cp out TestMisioneJashtme
if errorlevel 1 exit /b 1
java -cp out TestFaza5
if errorlevel 1 exit /b 1
java -cp out TestFaza6
if errorlevel 1 exit /b 1
java -cp out TestIntegrimFinal
if errorlevel 1 exit /b 1
java -cp out TestCivilizationScore
if errorlevel 1 exit /b 1
endlocal
