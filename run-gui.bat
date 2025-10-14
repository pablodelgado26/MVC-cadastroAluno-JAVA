@echo off
REM Script para executar a interface gráfica no Windows

echo ========================================
echo Iniciando Interface Grafica
echo ========================================

REM Verifica se o projeto foi compilado
if not exist "target\classes" (
    echo Projeto nao compilado. Compilando agora...
    call compile.bat
)

echo Iniciando aplicacao...
call mvn exec:java -Dexec.mainClass="view.MainView"

pause
