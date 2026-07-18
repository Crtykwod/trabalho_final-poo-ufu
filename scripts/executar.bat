@echo off
rem Compila (se necessario) e executa o jogo. Passe --demo para semente fixa.
setlocal

cd /d "%~dp0.."

if not exist out (
    call scripts\compilar.bat
)

java -cp out rpg.app.Principal %*
