@echo off
setlocal
cd /d "%~dp0"
call kompilo.bat
if errorlevel 1 exit /b 1
java -cp out TestFaza11
if errorlevel 1 exit /b 1
endlocal
