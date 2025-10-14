package controller;

import dao.AlunoDAO;
import model.Aluno;
import model.StatusAluno;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller para gerenciar operações relacionadas a Alunos
 */
public class AlunoController {
    private AlunoDAO alunoDAO;
    
    public AlunoController() {
        this.alunoDAO = new AlunoDAO();
    }
    
    /**
     * Cadastra um novo aluno
     */
    public int cadastrarAluno(String nome, String matricula, String email, LocalDate dataNascimento) throws SQLException {
        // Validações
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new IllegalArgumentException("Matrícula não pode ser vazia");
        }
        
        // Verifica se matrícula já existe
        Aluno alunoExistente = alunoDAO.buscarPorMatricula(matricula);
        if (alunoExistente != null) {
            throw new IllegalArgumentException("Matrícula já cadastrada");
        }
        
        Aluno aluno = new Aluno(0, nome, matricula, email, dataNascimento);
        return alunoDAO.inserir(aluno);
    }
    
    /**
     * Atualiza dados de um aluno
     */
    public void atualizarAluno(int id, String nome, String email, LocalDate dataNascimento) throws SQLException {
        Aluno aluno = alunoDAO.buscarPorId(id);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado");
        }
        
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setDataNascimento(dataNascimento);
        
        alunoDAO.atualizar(aluno);
    }
    
    /**
     * Remove um aluno
     */
    public void removerAluno(int id) throws SQLException {
        alunoDAO.deletar(id);
    }
    
    /**
     * Adiciona uma nota a um aluno
     */
    public void adicionarNota(int alunoId, double nota) throws SQLException {
        Aluno aluno = alunoDAO.buscarPorId(alunoId);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado");
        }
        
        aluno.adicionarNota(nota);
        alunoDAO.atualizar(aluno);
    }
    
    /**
     * Remove uma nota de um aluno
     */
    public void removerNota(int alunoId, int indiceNota) throws SQLException {
        Aluno aluno = alunoDAO.buscarPorId(alunoId);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado");
        }
        
        aluno.removerNota(indiceNota);
        alunoDAO.atualizar(aluno);
    }
    
    /**
     * Busca aluno por ID
     */
    public Aluno buscarAluno(int id) throws SQLException {
        return alunoDAO.buscarPorId(id);
    }
    
    /**
     * Busca aluno por matrícula
     */
    public Aluno buscarAlunoPorMatricula(String matricula) throws SQLException {
        return alunoDAO.buscarPorMatricula(matricula);
    }
    
    /**
     * Lista todos os alunos
     */
    public List<Aluno> listarTodosAlunos() throws SQLException {
        return alunoDAO.listarTodos();
    }
    
    /**
     * Lista alunos por status
     */
    public List<Aluno> listarAlunosPorStatus(StatusAluno status) throws SQLException {
        return alunoDAO.listarPorStatus(status);
    }
    
    /**
     * Obtém estatísticas dos alunos
     */
    public String obterEstatisticas() throws SQLException {
        List<Aluno> todos = alunoDAO.listarTodos();
        int aprovados = 0;
        int recuperacao = 0;
        int reprovados = 0;
        int cursando = 0;
        
        for (Aluno aluno : todos) {
            switch (aluno.getStatus()) {
                case APROVADO -> aprovados++;
                case RECUPERACAO -> recuperacao++;
                case REPROVADO -> reprovados++;
                case CURSANDO -> cursando++;
            }
        }
        
        return String.format(
            "Total: %d | Aprovados: %d | Recuperação: %d | Reprovados: %d | Cursando: %d",
            todos.size(), aprovados, recuperacao, reprovados, cursando
        );
    }
}
