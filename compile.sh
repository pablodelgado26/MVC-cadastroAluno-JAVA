#!/bin/bash

# Script para compilar o projeto

echo "========================================"
echo "Compilando Sistema de Cadastro de Alunos"
echo "========================================"

# Verifica se o Maven está instalado
if ! command -v mvn &> /dev/null
then
    echo "❌ Maven não encontrado. Por favor, instale o Maven primeiro."
    exit 1
fi

# Verifica se existe uma JVM compatível (Java 21+)
JAVA_CMD="${JAVA_HOME:+$JAVA_HOME/bin/java}"
if [ -z "$JAVA_CMD" ] || [ ! -x "$JAVA_CMD" ]; then
    if command -v java &> /dev/null; then
        JAVA_CMD="$(command -v java)"
    else
        echo "❌ Java não encontrado. Defina JAVA_HOME apontando para JDK 21+ ou instale Java 21." 
        exit 1
    fi
fi

JAVA_VERSION=$($JAVA_CMD -version 2>&1 | awk -F '"' '/version/ {print $2}')
JAVA_MAJOR=$(echo $JAVA_VERSION | sed -E 's/^([0-9]+).*/\1/')
if [ "$JAVA_MAJOR" -lt 21 ]; then
    echo "⚠️  Java versão $JAVA_VERSION detectada. É recomendado usar Java 21 ou superior." 
    echo "Defina JAVA_HOME para um JDK 21 se desejar compilar para Java 21." 
fi

# Limpa e compila
echo "🔨 Limpando projeto..."
mvn clean

echo "📦 Compilando projeto..."
mvn compile

if [ $? -eq 0 ]; then
    echo "✅ Compilação concluída com sucesso!"
    echo ""
    echo "Para executar a interface gráfica:"
    echo "  ./run-gui.sh"
    echo ""
    echo "Para executar a API REST:"
    echo "  ./run-api.sh"
else
    echo "❌ Erro na compilação!"
    exit 1
fi
