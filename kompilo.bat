@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
if errorlevel 1 exit /b 1
mkdir out
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -d out src\model\*.java src\graf\*.java src\algoritme\*.java src\*.java tests\*.java
if errorlevel 1 exit /b 1
echo Kompilimi i plote perfundoi me sukses.
endlocal
