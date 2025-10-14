#!/bin/bash

# Script para executar a interface gráfica

echo "========================================"
echo "Iniciando Interface Gráfica"
echo "========================================"

# Verifica se o projeto foi compilado
if [ ! -d "target/classes" ]; then
    echo "⚠️  Projeto não compilado. Executando setup..."
    ./setup.sh
fi

# Resolve comando java preferindo JAVA_HOME
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
elif command -v java &> /dev/null; then
    JAVA_CMD="$(command -v java)"
else
    echo "❌ Java não encontrado. Defina JAVA_HOME apontando para JDK 21+ ou instale Java 21." 
    exit 1
fi

JAVA_VERSION=$($JAVA_CMD -version 2>&1 | awk -F '"' '/version/ {print $2}')
JAVA_MAJOR=$(echo $JAVA_VERSION | sed -E 's/^([0-9]+).*/\1/')
if [ "$JAVA_MAJOR" -lt 21 ]; then
    echo "⚠️  Java versão $JAVA_VERSION detectada. A aplicação foi compilada para Java 21; execução com runtime mais antigo pode falhar." 
fi

echo "🚀 Iniciando aplicação..."
"$JAVA_CMD" -cp "target/classes:lib/*" view.MainView
