# Sistema de Cadastro de Alunos

Sistema completo para gerenciamento acadêmico desenvolvido em Java com arquitetura MVC. Permite cadastrar alunos, gerenciar notas, calcular médias automaticamente e classificar o status de aprovação de cada estudante.

## 📚 Para que serve?

Este sistema foi desenvolvido para instituições de ensino, escolas ou uso pessoal para:

- **Gerenciar cadastro de alunos** com dados pessoais (nome, matrícula, email, data de nascimento)
- **Controlar notas** de forma simples e organizada
- **Calcular médias automaticamente** sempre que notas são adicionadas ou removidas
- **Classificar status do aluno** baseado no desempenho:
  - ✅ **Aprovado** (média ≥ 7.0)
  - ⚠️ **Recuperação** (5.0 ≤ média < 7.0)
  - ❌ **Reprovado** (média < 5.0)
  - 📚 **Cursando** (sem notas lançadas)
- **Visualizar estatísticas** da turma em tempo real
- **Acessar via interface gráfica** ou **API REST** para integração com outros sistemas

## 🎯 Principais Recursos

- ✅ Interface gráfica amigável (Swing)
- ✅ API REST completa para integração
- ✅ Banco de dados SQLite embutido
- ✅ Operações CRUD completas (Create, Read, Update, Delete)
- ✅ Validações automáticas de dados
- ✅ Filtros por status de aprovação
- ✅ Estatísticas em tempo real
- ✅ Sistema independente, não requer servidor externo

## 🚀 Como Usar

### Pré-requisitos
- Java 17 ou superior instalado
- Maven (será instalado automaticamente se necessário)

### Opção 1: Interface Gráfica (Recomendado)

```bash
# Compilar o projeto
./compile.sh

# Executar a aplicação
./run-gui.sh
```

A interface permite:
- Cadastrar novos alunos
- Editar dados de alunos existentes
- Adicionar e remover notas
- Visualizar médias e status automaticamente
- Filtrar alunos por status
- Excluir alunos
- Ver estatísticas da turma

### Opção 2: API REST

```bash
# Iniciar a API
./run-api.sh
```

A API estará disponível em `http://localhost:8080` com os seguintes endpoints:

- `GET /api/alunos` - Listar todos os alunos
- `GET /api/alunos?status=APROVADO` - Filtrar por status
- `GET /api/aluno?id=1` - Buscar aluno por ID
- `POST /api/aluno` - Cadastrar novo aluno
- `PUT /api/aluno` - Atualizar dados do aluno
- `DELETE /api/aluno?id=1` - Remover aluno
- `POST /api/aluno/nota` - Adicionar nota
- `DELETE /api/aluno/nota` - Remover nota
- `GET /api/estatisticas` - Ver estatísticas

### Exemplo de Uso da API

```bash
# Cadastrar um aluno
curl -X POST http://localhost:8080/api/aluno \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "matricula": "2024001",
    "email": "joao@email.com"
  }'

# Adicionar nota
curl -X POST http://localhost:8080/api/aluno/nota \
  -H "Content-Type: application/json" \
  -d '{"alunoId": 1, "nota": 8.5}'

# Listar alunos aprovados
curl http://localhost:8080/api/alunos?status=APROVADO
```

## 🏗️ Arquitetura

Projeto desenvolvido seguindo o padrão **MVC (Model-View-Controller)**:

- **Model** (`src/model/`) - Classes de domínio (Aluno, StatusAluno)
- **View** (`src/view/`) - Interface gráfica com Swing
- **Controller** (`src/controller/`) - Lógica de negócios
- **DAO** (`src/dao/`) - Acesso a dados (persistência)
- **Database** (`src/database/`) - Configuração e conexão SQLite
- **API** (`src/api/`) - Endpoints REST
- **Util** (`src/util/`) - Classes auxiliares

## 🛠️ Tecnologias

- **Java 17** - Linguagem de programação
- **Maven** - Gerenciamento de dependências
- **Swing** - Interface gráfica desktop
- **SQLite** - Banco de dados embutido
- **Gson** - Serialização JSON
- **HttpServer** - Servidor HTTP nativo do Java

## � Banco de Dados

O sistema cria automaticamente um banco SQLite (`cadastro_alunos.db`) com duas tabelas:

- **aluno** - Dados pessoais, média e status
- **nota** - Notas vinculadas a cada aluno

Não é necessário configurar nada, o banco é criado automaticamente na primeira execução.

## 📝 Casos de Uso

**Para professores:**
- Cadastrar turma no início do semestre
- Lançar notas conforme avaliações
- Acompanhar desempenho em tempo real
- Identificar alunos em recuperação

**Para secretarias:**
- Manter cadastro atualizado de alunos
- Gerar relatórios de aprovação
- Consultar histórico de notas

**Para desenvolvedores:**
- Integrar com outros sistemas via API REST
- Adaptar para necessidades específicas
- Aprender arquitetura MVC em Java

---

**Projeto educacional open source** - Demonstra boas práticas de desenvolvimento Java com padrão MVC, persistência de dados e arquitetura em camadas.
