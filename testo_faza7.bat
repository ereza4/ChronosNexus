@echo off
setlocal
cd /d "%~dp0"
call "%~dp0testo_faza6.bat"
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -cp out -d out src\algoritme\DijkstraEksperimental.java src\Faza7Main.java tests\TestFaza7.java
if errorlevel 1 exit /b 1
java -cp out TestFaza7
if errorlevel 1 exit /b 1
python scripts\testo_gjenerim.py
if errorlevel 1 exit /b 1
echo TESTET E FAZAVE 1-7 PERFUNDUAN ME SUKSES.
endlocal
