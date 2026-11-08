@echo off
setlocal
cd /d "%~dp0"
if not exist "data\test5\planetet.csv" (
  echo GABIM: Mungon data\test5\planetet.csv. Ruaj dataset-in e Fazes 1.
  exit /b 1
)
if not exist "data\test5\infrastruktura.csv" (
  echo GABIM: Mungon data\test5\infrastruktura.csv nga Faza 3.
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\Infrastrukture.java src\algoritme\RezultatKnapsack.java src\algoritme\KnapsackDP.java src\algoritme\KnapsackGreedy.java src\algoritme\LexuesInfrastrukture.java src\Faza3Main.java tests\TestFaza3.java
if errorlevel 1 exit /b 1
java -cp out TestFaza3
if errorlevel 1 exit /b 1
java -cp out Faza3Main 100
if errorlevel 1 exit /b 1
endlocal
