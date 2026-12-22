@echo off
cd /d "%~dp0"
java -jar "LuckyOrbit.jar"
if errorlevel 1 pause
