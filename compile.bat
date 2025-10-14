@echo off
REM Script para compilar o projeto no Windows

echo ========================================
echo Compilando Sistema de Cadastro de Alunos
echo ========================================

REM Verifica se o Maven está instalado
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven não encontrado. Por favor, instale o Maven primeiro.
    exit /b 1
)

REM Limpa e compila
echo Limpando projeto...
call mvn clean

echo Compilando projeto...
call mvn compile

if %ERRORLEVEL% EQU 0 (
    echo Compilacao concluida com sucesso!
    echo.
    echo Para executar a interface grafica:
    echo   run-gui.bat
    echo.
    echo Para executar a API REST:
    echo   run-api.bat
) else (
    echo Erro na compilacao!
    exit /b 1
)

pause
