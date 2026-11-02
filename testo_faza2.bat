@echo off
setlocal
cd /d "%~dp0"
if not exist "data\test5\planetet.csv" (
  echo GABIM: Mungon data\test5\planetet.csv. Kopjo CSV-te e Fazes 1.
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\*.java src\graf\*.java src\algoritme\*.java src\Faza2Main.java tests\TestFaza2.java
if errorlevel 1 exit /b 1
java -cp out TestFaza2
if errorlevel 1 exit /b 1
java -cp out Faza2Main 1 5 FURNIZIM
if errorlevel 1 exit /b 1
endlocal
