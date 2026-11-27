@echo off
setlocal
cd /d "%~dp0"
call "%~dp0kompilo.bat"
if errorlevel 1 exit /b 1
if "%~1"=="" (
  python scripts\profilizo_performance.py small medium large
) else (
  python scripts\profilizo_performance.py %*
)
exit /b %errorlevel%
