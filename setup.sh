#!/bin/bash

# Script para baixar dependências e compilar o projeto sem Maven

echo "========================================"
echo "Configurando Sistema de Cadastro de Alunos"
echo "========================================"

# Cria diretórios necessários
mkdir -p lib
mkdir -p target/classes

# Download das dependências
echo "📦 Baixando dependências..."

# SQLite JDBC Driver
if [ ! -f "lib/sqlite-jdbc-3.45.0.0.jar" ]; then
    echo "Baixando SQLite JDBC..."
    curl -L -o lib/sqlite-jdbc-3.45.0.0.jar \
        https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
fi

# Gson
if [ ! -f "lib/gson-2.10.1.jar" ]; then
    echo "Baixando Gson..."
    curl -L -o lib/gson-2.10.1.jar \
        https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
fi

# SLF4J API (necessário para SQLite)
if [ ! -f "lib/slf4j-api-2.0.9.jar" ]; then
    echo "Baixando SLF4J API..."
    curl -L -o lib/slf4j-api-2.0.9.jar \
        https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar
fi

# SLF4J Simple (implementação básica)
if [ ! -f "lib/slf4j-simple-2.0.9.jar" ]; then
    echo "Baixando SLF4J Simple..."
    curl -L -o lib/slf4j-simple-2.0.9.jar \
        https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar
fi

echo "✅ Dependências baixadas!"
echo ""

# Compilação
echo "🔨 Compilando projeto..."

# Compila todos os arquivos Java (ordem de dependências)
javac -d target/classes -cp "lib/*" -sourcepath src \
    src/model/*.java

javac -d target/classes -cp "lib/*:target/classes" -sourcepath src \
    src/database/*.java \
    src/util/*.java

javac -d target/classes -cp "lib/*:target/classes" -sourcepath src \
    src/dao/*.java

javac -d target/classes -cp "lib/*:target/classes" -sourcepath src \
    src/controller/*.java

javac -d target/classes -cp "lib/*:target/classes" -sourcepath src \
    src/api/*.java \
    src/view/*.java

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
