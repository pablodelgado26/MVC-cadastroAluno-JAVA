@echo off
REM Script para executar a API REST no Windows

echo ========================================
echo Iniciando API REST
echo ========================================

REM Verifica se o projeto foi compilado
if not exist "target\classes" (
    echo Projeto nao compilado. Compilando agora...
    call compile.bat
)

echo Iniciando API na porta 8080...
call mvn exec:java -Dexec.mainClass="api.AlunoAPI"

pause
