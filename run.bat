@echo off
title Hostel Complaint Management System
echo ====================================================================
echo Starting Hostel Complaint Management System...
echo ====================================================================

if not exist bin (
    mkdir bin
)

echo Compiling Java source files...
javac -cp "lib\mysql-connector-j.jar;bin" -d bin src\hostelcomplaint\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed! Please ensure JDK 17+ is installed and configured on PATH.
    pause
    exit /b %errorlevel%
)

echo Launching desktop application...
java -cp "bin;lib\mysql-connector-j.jar" hostelcomplaint.Main
if %errorlevel% neq 0 (
    echo [ERROR] Application terminated with error.
    pause
)

