@echo off
setlocal
cd /d "%~dp0"
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle 8.7 is not installed or not added to PATH.
  echo Install Gradle 8.7, then run this file again.
  pause
  exit /b 1
)
gradle wrapper --gradle-version 8.7 --distribution-type bin
if errorlevel 1 (
  echo Wrapper generation failed.
  pause
  exit /b 1
)
echo Gradle Wrapper files generated successfully.
pause
