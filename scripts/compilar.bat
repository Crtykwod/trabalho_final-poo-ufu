@echo off
rem Compila todo o codigo-fonte em out\, usando o javac do PATH.
setlocal

cd /d "%~dp0.."

dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
set STATUS=%ERRORLEVEL%
del sources.txt
exit /b %STATUS%
