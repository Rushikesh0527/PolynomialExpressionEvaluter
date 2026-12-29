@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install a Java 17 or newer runtime, then try again.
  echo Download: https://adoptium.net/
  pause
  exit /b 1
)
java -jar "%~dp0PolynomialEvaluator.jar"
echo.
pause
