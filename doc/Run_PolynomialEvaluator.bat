@echo off
setlocal EnableDelayedExpansion
title Polynomial Expression Evaluator

REM ------------------------------------------------------------------
REM  Polynomial Expression Evaluator - Windows launcher
REM  Double-click this file to compile and run the project.
REM
REM  This file can live ANYWHERE inside the project folder. It looks for
REM  the project root (folder containing src\Main.java and errorhandling\)
REM  by walking up from its own location, so it keeps working after moving.
REM ------------------------------------------------------------------

set "ROOT="
set "DIR=%~dp0"

REM 1) Walk up from the script's folder
:findroot
if exist "!DIR!src\Main.java" if exist "!DIR!errorhandling\" (
    set "ROOT=!DIR!"
    goto :found
)
for %%I in ("!DIR!..") do set "PARENT=%%~fI"
if not "!PARENT:~-1!"=="\" set "PARENT=!PARENT!\"
if /I "!PARENT!"=="!DIR!" goto :trydown
set "DIR=!PARENT!"
goto :findroot

REM 2) Fallback: search below the script's folder
:trydown
for /r "%~dp0" %%F in (Main.java) do (
    if exist "%%~dpF..\errorhandling\" if not defined ROOT (
        for %%R in ("%%~dpF..") do set "ROOT=%%~fR\"
    )
)
if not defined ROOT (
    echo ERROR: Could not find the project ^(src\Main.java + errorhandling\^).
    echo Keep this file inside the project folder.
    goto :end
)

:found
where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java JDK not found ^(javac^).
    echo Install a JDK ^(e.g. Temurin / Oracle JDK 17+^) and make sure it is on PATH.
    goto :end
)

cd /d "!ROOT!"
echo Project folder: !CD!
echo Compiling...
if exist build rmdir /s /q build
mkdir build

REM -sourcepath lets javac find every dependency (src\* and errorhandling\*) automatically
javac -encoding UTF-8 -d build -sourcepath "src;." src\Main.java
if errorlevel 1 (
    echo.
    echo Compilation failed.
    goto :end
)

echo Running...
echo ------------------------------------------------------------
java -cp build Main
echo ------------------------------------------------------------

:end
echo.
pause
endlocal
