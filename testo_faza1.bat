@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\Planet.java src\model\Rruge.java src\model\ResursPlanet.java src\graf\Graf.java src\graf\LexuesIDhenave.java src\Faza1Main.java tests\TestFaza1.java
if errorlevel 1 exit /b 1
java -cp out TestFaza1
if errorlevel 1 exit /b 1
java -cp out Faza1Main data\test5
if errorlevel 1 exit /b 1
