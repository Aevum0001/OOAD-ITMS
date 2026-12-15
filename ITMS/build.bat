@echo off
rem Compile ITMS on Windows. Double-click or run from cmd: build.bat
rem If you add a new package folder under src\itms, add it here and in build.sh.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\itms\*.java src\itms\entity\*.java src\itms\data\*.java src\itms\control\*.java src\itms\boundary\*.java
if errorlevel 1 (
  echo Build FAILED.
  exit /b 1
)
echo Build OK. Start the program with: run.bat
