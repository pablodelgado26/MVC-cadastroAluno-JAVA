package dao;

import database.DatabaseConnection;
import model.Aluno;
import model.StatusAluno;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO (Data Access Object) para operações CRUD de Aluno
 */
public class AlunoDAO {
    
    /**
     * Insere um novo aluno no banco de dados
     */
    public int inserir(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno (nome, matricula, email, data_nascimento, media, status) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, aluno.getNome());
            pstmt.setString(2, aluno.getMatricula());
            pstmt.setString(3, aluno.getEmail());
            pstmt.setString(4, aluno.getDataNascimento() != null ? aluno.getDataNascimento().toString() : null);
            pstmt.setDouble(5, aluno.getMedia());
            pstmt.setString(6, aluno.getStatus().name());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        aluno.setId(id);
                        
                        // Insere as notas do aluno
                        inserirNotas(aluno);
                        
                        return id;
                    }
                }
            }
            
            throw new SQLException("Falha ao inserir aluno, nenhum ID obtido.");
        }
    }
    
    /**
     * Insere as notas de um aluno no banco de dados
     */
    private void inserirNotas(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO nota (aluno_id, valor) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (Double nota : aluno.getNotas()) {
                pstmt.setInt(1, aluno.getId());
                pstmt.setDouble(2, nota);
                pstmt.executeUpdate();
            }
        }
    }
    
    /**
     * Atualiza os dados de um aluno
     */
    public void atualizar(Aluno aluno) throws SQLException {
        String sql = "UPDATE aluno SET nome = ?, matricula = ?, email = ?, data_nascimento = ?, media = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, aluno.getNome());
            pstmt.setString(2, aluno.getMatricula());
            pstmt.setString(3, aluno.getEmail());
            pstmt.setString(4, aluno.getDataNascimento() != null ? aluno.getDataNascimento().toString() : null);
            pstmt.setDouble(5, aluno.getMedia());
            pstmt.setString(6, aluno.getStatus().name());
            pstmt.setInt(7, aluno.getId());
            
            pstmt.executeUpdate();
            
            // Atualiza as notas
            deletarNotas(aluno.getId());
            inserirNotas(aluno);
        }
    }
    
    /**
     * Remove um aluno do banco de dados
     */
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM aluno WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Remove todas as notas de um aluno
     */
    private void deletarNotas(int alunoId) throws SQLException {
        String sql = "DELETE FROM nota WHERE aluno_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, alunoId);
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Busca um aluno por ID
     */
    public Aluno buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM aluno WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Aluno aluno = mapResultSetToAluno(rs);
                    carregarNotas(aluno);
                    return aluno;
                }
            }
        }
        
        return null;
    }
    
    /**
     * Busca um aluno por matrícula
     */
    public Aluno buscarPorMatricula(String matricula) throws SQLException {
        String sql = "SELECT * FROM aluno WHERE matricula = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, matricula);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Aluno aluno = mapResultSetToAluno(rs);
                    carregarNotas(aluno);
                    return aluno;
                }
            }
        }
        
        return null;
    }
    
    /**
     * Lista todos os alunos
     */
    public List<Aluno> listarTodos() throws SQLException {
        String sql = "SELECT * FROM aluno ORDER BY nome";
        List<Aluno> alunos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Aluno aluno = mapResultSetToAluno(rs);
                carregarNotas(aluno);
                alunos.add(aluno);
            }
        }
        
        return alunos;
    }
    
    /**
     * Lista alunos por status
     */
    public List<Aluno> listarPorStatus(StatusAluno status) throws SQLException {
        String sql = "SELECT * FROM aluno WHERE status = ? ORDER BY nome";
        List<Aluno> alunos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Aluno aluno = mapResultSetToAluno(rs);
                    carregarNotas(aluno);
                    alunos.add(aluno);
                }
            }
        }
        
        return alunos;
    }
    
    /**
     * Carrega as notas de um aluno
     */
    private void carregarNotas(Aluno aluno) throws SQLException {
        String sql = "SELECT valor FROM nota WHERE aluno_id = ? ORDER BY data_lancamento";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, aluno.getId());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Double> notas = new ArrayList<>();
                while (rs.next()) {
                    notas.add(rs.getDouble("valor"));
                }
                aluno.setNotas(notas);
            }
        }
    }
    
    /**
     * Mapeia um ResultSet para um objeto Aluno
     */
    private Aluno mapResultSetToAluno(ResultSet rs) throws SQLException {
        Aluno aluno = new Aluno();
        aluno.setId(rs.getInt("id"));
        aluno.setNome(rs.getString("nome"));
        aluno.setMatricula(rs.getString("matricula"));
        aluno.setEmail(rs.getString("email"));
        
        String dataNascStr = rs.getString("data_nascimento");
        if (dataNascStr != null && !dataNascStr.isEmpty()) {
            aluno.setDataNascimento(LocalDate.parse(dataNascStr));
        }
        
        aluno.setMedia(rs.getDouble("media"));
        aluno.setStatus(StatusAluno.valueOf(rs.getString("status")));
        
        return aluno;
    }
}
