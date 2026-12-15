@echo off
rem Compile program + tests and run both test suites (no JUnit needed).
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\itms\*.java src\itms\entity\*.java src\itms\data\*.java src\itms\control\*.java src\itms\boundary\*.java test\itms\tests\*.java
if errorlevel 1 exit /b 1
java -cp out itms.tests.ModelSelfTests
echo.
java -cp out itms.tests.FunctionalTests
