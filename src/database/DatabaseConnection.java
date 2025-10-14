package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe responsável pela conexão com o banco de dados SQLite
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:cadastro_alunos.db";
    private static Connection connection = null;
    
    /**
     * Obtém uma conexão com o banco de dados
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                System.out.println("Conexão com o banco de dados estabelecida!");
            } catch (ClassNotFoundException e) {
                System.err.println("Driver SQLite não encontrado!");
                throw new SQLException("Driver não encontrado", e);
            }
        }
        return connection;
    }
    
    /**
     * Fecha a conexão com o banco de dados
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexão com o banco de dados fechada!");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
    
    /**
     * Inicializa o banco de dados criando as tabelas necessárias
     */
    public static void initializeDatabase() {
        String createAlunoTable = """
            CREATE TABLE IF NOT EXISTS aluno (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                matricula TEXT UNIQUE NOT NULL,
                email TEXT,
                data_nascimento TEXT,
                media REAL DEFAULT 0.0,
                status TEXT DEFAULT 'CURSANDO'
            )
        """;
        
        String createNotaTable = """
            CREATE TABLE IF NOT EXISTS nota (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                aluno_id INTEGER NOT NULL,
                valor REAL NOT NULL CHECK(valor >= 0 AND valor <= 10),
                data_lancamento TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (aluno_id) REFERENCES aluno(id) ON DELETE CASCADE
            )
        """;
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createAlunoTable);
            stmt.execute(createNotaTable);
            
            System.out.println("Tabelas criadas com sucesso!");
            
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
