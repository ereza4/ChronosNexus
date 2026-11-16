@echo off
setlocal
cd /d "%~dp0"
if not exist "data\test5\planetet.csv" (
  echo GABIM: Mungon data\test5\planetet.csv
  exit /b 1
)
if not exist "data\test5\rruget.csv" (
  echo GABIM: Mungon data\test5\rruget.csv
  exit /b 1
)
if not exist "data\test5\resurset.csv" (
  echo GABIM: Mungon data\test5\resurset.csv
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\Planet.java src\model\Rruge.java src\model\ResursPlanet.java src\model\ParashikimResursi.java src\model\PlanTransferimi.java src\graf\Graf.java src\graf\LexuesIDhenave.java src\graf\Dijkstra.java src\graf\RezultatRruge.java src\algoritme\KostoRruges.java src\algoritme\ParashikimResursesh.java src\algoritme\ShperndarjeGreedy.java src\algoritme\RezultatShperndarjeje.java src\Faza4Main.java tests\TestFaza4.java
if errorlevel 1 exit /b 1
java -cp out TestFaza4
if errorlevel 1 exit /b 1
java -cp out Faza4Main 7 2
if errorlevel 1 exit /b 1
endlocal
