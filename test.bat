@echo off
title Hostel Complaint Management System - Integration Test Suite
echo ====================================================================
echo Running Automated Test Suite (10 Workflows & Screenshot Generator)
echo ====================================================================

if not exist bin (
    mkdir bin
)

echo Compiling test suite...
javac -cp "lib\mysql-connector-j.jar;bin" -d bin src\hostelcomplaint\*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %errorlevel%
)

echo Executing tests...
java -cp "bin;lib\mysql-connector-j.jar" hostelcomplaint.AppTestSuite
pause

