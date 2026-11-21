@echo off
setlocal
cd /d "%~dp0"
if not exist "data\test5\planetet.csv" (
  echo GABIM: Mungon data\test5\planetet.csv
  exit /b 1
)
if not exist "data\test5\anijet.csv" (
  echo GABIM: Mungon data\test5\anijet.csv
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -d out ^
  src\model\Anije.java ^
  src\model\CaktimMisioni.java ^
  src\model\Infrastrukture.java ^
  src\model\Mision.java ^
  src\model\NgjarjeGalaktike.java ^
  src\model\ParashikimResursi.java ^
  src\model\PlanTransferimi.java ^
  src\model\Planet.java ^
  src\model\ResursPlanet.java ^
  src\model\Rruge.java ^
  src\graf\Dijkstra.java ^
  src\graf\Graf.java ^
  src\graf\LexuesIDhenave.java ^
  src\graf\RezultatRruge.java ^
  src\algoritme\CacheRrugesh.java ^
  src\algoritme\KnapsackDP.java ^
  src\algoritme\KnapsackGreedy.java ^
  src\algoritme\KostoRruges.java ^
  src\algoritme\LexuesAnijesh.java ^
  src\algoritme\LexuesInfrastrukture.java ^
  src\algoritme\ParashikimResursesh.java ^
  src\algoritme\PlanifikimMisioneve.java ^
  src\algoritme\RezultatKnapsack.java ^
  src\algoritme\RezultatMisioneve.java ^
  src\algoritme\RezultatShperndarjeje.java ^
  src\algoritme\RezultatCivilizimi.java ^
  src\algoritme\VleresimCivilizimi.java ^
  src\algoritme\RiplanifikimSelektiv.java ^
  src\algoritme\ShperndarjeGreedy.java ^
  src\Faza1Main.java ^
  src\Faza2Main.java ^
  src\Faza3Main.java ^
  src\Faza4Main.java ^
  src\Faza5Main.java ^
  src\Faza6Main.java ^
  src\Main.java ^
  tests\TestFaza1.java ^
  tests\TestFaza2.java ^
  tests\TestFaza3.java ^
  tests\TestFaza4.java ^
  tests\TestFaza5.java ^
  tests\TestFaza6.java
if errorlevel 1 exit /b 1
for %%T in (TestFaza1 TestFaza2 TestFaza3 TestFaza4 TestFaza5 TestFaza6) do (
  echo.
  echo === REGRESIONI: %%T ===
  java -cp out %%T
  if errorlevel 1 exit /b 1
)
echo.
echo === DEMONSTRIMI I FAZES 6 ===
java -cp out Faza6Main 7 2
if errorlevel 1 exit /b 1
endlocal
