#!/bin/bash

# Script de comandos úteis para o Sistema de Cadastro de Alunos

echo "╔═══════════════════════════════════════════════════════════╗"
echo "║  Sistema de Cadastro de Alunos - Menu de Comandos        ║"
echo "╚═══════════════════════════════════════════════════════════╝"
echo ""

PS3='Escolha uma opção: '
options=(
    "1. Configurar projeto (primeira vez)"
    "2. Executar Interface Gráfica"
    "3. Executar API REST"
    "4. Testar API REST"
    "5. Ver estatísticas do projeto"
    "6. Limpar banco de dados"
    "7. Compilar novamente"
    "8. Verificar dependências"
    "9. Gerar JAR executável"
    "10. Ver logs da última execução"
    "11. Backup do banco de dados"
    "12. Restaurar banco de dados"
    "13. Verificar porta 8080"
    "14. Sair"
)

select opt in "${options[@]}"
do
    case $opt in
        "1. Configurar projeto (primeira vez)")
            echo "🔨 Configurando projeto..."
            ./setup.sh
            break
            ;;
        "2. Executar Interface Gráfica")
            echo "🖥️  Iniciando Interface Gráfica..."
            ./run-gui.sh
            break
            ;;
        "3. Executar API REST")
            echo "🌐 Iniciando API REST..."
            ./run-api.sh
            break
            ;;
        "4. Testar API REST")
            echo "🧪 Testando API REST..."
            echo "⚠️  Certifique-se de que a API está rodando em outro terminal!"
            read -p "Pressione Enter para continuar..."
            ./test-api.sh
            break
            ;;
        "5. Ver estatísticas do projeto")
            echo "📊 Estatísticas do Projeto:"
            echo ""
            echo "Linhas de código Java:"
            wc -l src/**/*.java | tail -1
            echo ""
            echo "Total de arquivos Java:"
            find src -name "*.java" | wc -l
            echo ""
            echo "Total de arquivos de documentação:"
            ls -1 *.md | wc -l
            echo ""
            echo "Tamanho das dependências:"
            du -sh lib/
            echo ""
            if [ -f "cadastro_alunos.db" ]; then
                echo "Tamanho do banco de dados:"
                ls -lh cadastro_alunos.db | awk '{print $5}'
                echo ""
                echo "Total de alunos cadastrados:"
                sqlite3 cadastro_alunos.db "SELECT COUNT(*) FROM aluno;" 2>/dev/null || echo "Banco vazio"
            fi
            break
            ;;
        "6. Limpar banco de dados")
            echo "⚠️  ATENÇÃO: Esta ação irá apagar todos os dados!"
            read -p "Deseja continuar? (s/n) " -n 1 -r
            echo
            if [[ $REPLY =~ ^[Ss]$ ]]; then
                rm -f cadastro_alunos.db
                echo "✅ Banco de dados removido!"
                echo "Execute a aplicação novamente para criar um novo banco vazio."
            else
                echo "❌ Operação cancelada."
            fi
            break
            ;;
        "7. Compilar novamente")
            echo "🔨 Compilando projeto..."
            ./setup.sh
            break
            ;;
        "8. Verificar dependências")
            echo "📦 Verificando dependências..."
            echo ""
            if [ -d "lib" ]; then
                echo "Dependências encontradas:"
                ls -lh lib/
            else
                echo "❌ Pasta lib/ não encontrada!"
                echo "Execute ./setup.sh para baixar as dependências."
            fi
            break
            ;;
        "9. Gerar JAR executável")
            echo "📦 Gerando JAR executável..."
            if command -v mvn &> /dev/null; then
                mvn clean package
                echo "✅ JAR gerado em target/cadastro-aluno-1.0.0.jar"
            else
                echo "❌ Maven não instalado!"
                echo "Instale com: sudo apt install maven"
            fi
            break
            ;;
        "10. Ver logs da última execução")
            echo "📜 Logs não implementados ainda."
            echo "Os logs aparecem no terminal onde a aplicação foi executada."
            break
            ;;
        "11. Backup do banco de dados")
            if [ -f "cadastro_alunos.db" ]; then
                BACKUP_FILE="cadastro_alunos_backup_$(date +%Y%m%d_%H%M%S).db"
                cp cadastro_alunos.db "$BACKUP_FILE"
                echo "✅ Backup criado: $BACKUP_FILE"
            else
                echo "❌ Banco de dados não encontrado!"
            fi
            break
            ;;
        "12. Restaurar banco de dados")
            echo "Backups disponíveis:"
            ls -1 cadastro_alunos_backup_*.db 2>/dev/null || echo "Nenhum backup encontrado"
            echo ""
            read -p "Digite o nome do arquivo de backup: " backup_file
            if [ -f "$backup_file" ]; then
                cp "$backup_file" cadastro_alunos.db
                echo "✅ Banco restaurado!"
            else
                echo "❌ Arquivo não encontrado!"
            fi
            break
            ;;
        "13. Verificar porta 8080")
            echo "🔍 Verificando porta 8080..."
            if command -v lsof &> /dev/null; then
                lsof -i :8080 || echo "✅ Porta 8080 está livre"
            else
                netstat -tuln | grep 8080 || echo "✅ Porta 8080 está livre"
            fi
            break
            ;;
        "14. Sair")
            echo "👋 Até logo!"
            break
            ;;
        *) 
            echo "❌ Opção inválida $REPLY"
            ;;
    esac
done
