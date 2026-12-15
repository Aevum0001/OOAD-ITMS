@echo off
rem Start ITMS with the sample data in .\data (build first with build.bat).
cd /d "%~dp0"
java -cp out itms.Main data
