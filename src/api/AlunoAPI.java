package api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import controller.AlunoController;
import model.Aluno;
import model.StatusAluno;
import util.LocalDateAdapter;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * API REST para gerenciamento de alunos
 */
public class AlunoAPI {
    private static final int PORT = 8080;
    private AlunoController controller;
    private Gson gson;
    
    public AlunoAPI() {
        this.controller = new AlunoController();
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();
    }
    
    public void iniciar() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Endpoints
        server.createContext("/api/alunos", new ListarAlunosHandler());
        server.createContext("/api/aluno", new AlunoHandler());
        server.createContext("/api/aluno/nota", new NotaHandler());
        server.createContext("/api/estatisticas", new EstatisticasHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("=================================================");
        System.out.println("API REST iniciada em http://localhost:" + PORT);
        System.out.println("=================================================");
        System.out.println("Endpoints disponíveis:");
        System.out.println("  GET    /api/alunos              - Lista todos os alunos");
        System.out.println("  GET    /api/alunos?status=X     - Lista alunos por status");
        System.out.println("  GET    /api/aluno?id=X          - Busca aluno por ID");
        System.out.println("  POST   /api/aluno               - Cadastra novo aluno");
        System.out.println("  PUT    /api/aluno               - Atualiza aluno");
        System.out.println("  DELETE /api/aluno?id=X          - Remove aluno");
        System.out.println("  POST   /api/aluno/nota          - Adiciona nota ao aluno");
        System.out.println("  DELETE /api/aluno/nota          - Remove nota do aluno");
        System.out.println("  GET    /api/estatisticas        - Obtém estatísticas");
        System.out.println("=================================================");
    }
    
    // Handler para listar alunos
    class ListarAlunosHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    Map<String, String> params = queryToMap(exchange.getRequestURI().getQuery());
                    List<Aluno> alunos;
                    
                    if (params.containsKey("status")) {
                        String statusStr = params.get("status").toUpperCase();
                        StatusAluno status = StatusAluno.valueOf(statusStr);
                        alunos = controller.listarAlunosPorStatus(status);
                    } else {
                        alunos = controller.listarTodosAlunos();
                    }
                    
                    String jsonResponse = gson.toJson(alunos);
                    enviarResposta(exchange, 200, jsonResponse);
                    
                } catch (IllegalArgumentException e) {
                    enviarErro(exchange, 400, "Status inválido");
                } catch (SQLException e) {
                    enviarErro(exchange, 500, "Erro ao buscar alunos: " + e.getMessage());
                }
            } else {
                enviarErro(exchange, 405, "Método não permitido");
            }
        }
    }
    
    // Handler para operações CRUD de aluno
    class AlunoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            
            switch (method) {
                case "GET" -> handleGet(exchange);
                case "POST" -> handlePost(exchange);
                case "PUT" -> handlePut(exchange);
                case "DELETE" -> handleDelete(exchange);
                default -> enviarErro(exchange, 405, "Método não permitido");
            }
        }
        
        private void handleGet(HttpExchange exchange) throws IOException {
            try {
                Map<String, String> params = queryToMap(exchange.getRequestURI().getQuery());
                
                if (params.containsKey("id")) {
                    int id = Integer.parseInt(params.get("id"));
                    Aluno aluno = controller.buscarAluno(id);
                    
                    if (aluno != null) {
                        String jsonResponse = gson.toJson(aluno);
                        enviarResposta(exchange, 200, jsonResponse);
                    } else {
                        enviarErro(exchange, 404, "Aluno não encontrado");
                    }
                } else if (params.containsKey("matricula")) {
                    String matricula = params.get("matricula");
                    Aluno aluno = controller.buscarAlunoPorMatricula(matricula);
                    
                    if (aluno != null) {
                        String jsonResponse = gson.toJson(aluno);
                        enviarResposta(exchange, 200, jsonResponse);
                    } else {
                        enviarErro(exchange, 404, "Aluno não encontrado");
                    }
                } else {
                    enviarErro(exchange, 400, "Parâmetro 'id' ou 'matricula' é obrigatório");
                }
                
            } catch (NumberFormatException e) {
                enviarErro(exchange, 400, "ID inválido");
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao buscar aluno: " + e.getMessage());
            }
        }
        
        private void handlePost(HttpExchange exchange) throws IOException {
            try {
                String requestBody = lerRequestBody(exchange);
                Map<String, Object> dados = gson.fromJson(requestBody, Map.class);
                
                String nome = (String) dados.get("nome");
                String matricula = (String) dados.get("matricula");
                String email = (String) dados.get("email");
                LocalDate dataNascimento = null;
                
                if (dados.containsKey("dataNascimento")) {
                    dataNascimento = LocalDate.parse((String) dados.get("dataNascimento"));
                }
                
                int id = controller.cadastrarAluno(nome, matricula, email, dataNascimento);
                Aluno aluno = controller.buscarAluno(id);
                
                String jsonResponse = gson.toJson(aluno);
                enviarResposta(exchange, 201, jsonResponse);
                
            } catch (IllegalArgumentException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao cadastrar aluno: " + e.getMessage());
            } catch (Exception e) {
                enviarErro(exchange, 400, "Dados inválidos: " + e.getMessage());
            }
        }
        
        private void handlePut(HttpExchange exchange) throws IOException {
            try {
                String requestBody = lerRequestBody(exchange);
                Map<String, Object> dados = gson.fromJson(requestBody, Map.class);
                
                int id = ((Double) dados.get("id")).intValue();
                String nome = (String) dados.get("nome");
                String email = (String) dados.get("email");
                LocalDate dataNascimento = null;
                
                if (dados.containsKey("dataNascimento")) {
                    dataNascimento = LocalDate.parse((String) dados.get("dataNascimento"));
                }
                
                controller.atualizarAluno(id, nome, email, dataNascimento);
                Aluno aluno = controller.buscarAluno(id);
                
                String jsonResponse = gson.toJson(aluno);
                enviarResposta(exchange, 200, jsonResponse);
                
            } catch (IllegalArgumentException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao atualizar aluno: " + e.getMessage());
            } catch (Exception e) {
                enviarErro(exchange, 400, "Dados inválidos: " + e.getMessage());
            }
        }
        
        private void handleDelete(HttpExchange exchange) throws IOException {
            try {
                Map<String, String> params = queryToMap(exchange.getRequestURI().getQuery());
                
                if (!params.containsKey("id")) {
                    enviarErro(exchange, 400, "Parâmetro 'id' é obrigatório");
                    return;
                }
                
                int id = Integer.parseInt(params.get("id"));
                controller.removerAluno(id);
                
                Map<String, String> response = new HashMap<>();
                response.put("message", "Aluno removido com sucesso");
                
                String jsonResponse = gson.toJson(response);
                enviarResposta(exchange, 200, jsonResponse);
                
            } catch (NumberFormatException e) {
                enviarErro(exchange, 400, "ID inválido");
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao remover aluno: " + e.getMessage());
            }
        }
    }
    
    // Handler para operações com notas
    class NotaHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            
            switch (method) {
                case "POST" -> handlePost(exchange);
                case "DELETE" -> handleDelete(exchange);
                default -> enviarErro(exchange, 405, "Método não permitido");
            }
        }
        
        private void handlePost(HttpExchange exchange) throws IOException {
            try {
                String requestBody = lerRequestBody(exchange);
                Map<String, Object> dados = gson.fromJson(requestBody, Map.class);
                
                int alunoId = ((Double) dados.get("alunoId")).intValue();
                double nota = (Double) dados.get("nota");
                
                controller.adicionarNota(alunoId, nota);
                Aluno aluno = controller.buscarAluno(alunoId);
                
                String jsonResponse = gson.toJson(aluno);
                enviarResposta(exchange, 200, jsonResponse);
                
            } catch (IllegalArgumentException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao adicionar nota: " + e.getMessage());
            } catch (Exception e) {
                enviarErro(exchange, 400, "Dados inválidos: " + e.getMessage());
            }
        }
        
        private void handleDelete(HttpExchange exchange) throws IOException {
            try {
                String requestBody = lerRequestBody(exchange);
                Map<String, Object> dados = gson.fromJson(requestBody, Map.class);
                
                int alunoId = ((Double) dados.get("alunoId")).intValue();
                int indiceNota = ((Double) dados.get("indiceNota")).intValue();
                
                controller.removerNota(alunoId, indiceNota);
                Aluno aluno = controller.buscarAluno(alunoId);
                
                String jsonResponse = gson.toJson(aluno);
                enviarResposta(exchange, 200, jsonResponse);
                
            } catch (IllegalArgumentException e) {
                enviarErro(exchange, 400, e.getMessage());
            } catch (SQLException e) {
                enviarErro(exchange, 500, "Erro ao remover nota: " + e.getMessage());
            } catch (Exception e) {
                enviarErro(exchange, 400, "Dados inválidos: " + e.getMessage());
            }
        }
    }
    
    // Handler para estatísticas
    class EstatisticasHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    String estatisticas = controller.obterEstatisticas();
                    
                    Map<String, String> response = new HashMap<>();
                    response.put("estatisticas", estatisticas);
                    
                    String jsonResponse = gson.toJson(response);
                    enviarResposta(exchange, 200, jsonResponse);
                    
                } catch (SQLException e) {
                    enviarErro(exchange, 500, "Erro ao obter estatísticas: " + e.getMessage());
                }
            } else {
                enviarErro(exchange, 405, "Método não permitido");
            }
        }
    }
    
    // Métodos auxiliares
    private void enviarResposta(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
    
    private void enviarErro(HttpExchange exchange, int statusCode, String mensagem) throws IOException {
        Map<String, String> error = new HashMap<>();
        error.put("error", mensagem);
        
        String jsonResponse = gson.toJson(error);
        enviarResposta(exchange, statusCode, jsonResponse);
    }
    
    private String lerRequestBody(HttpExchange exchange) throws IOException {
        try (Scanner scanner = new Scanner(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            return scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
        }
    }
    
    private Map<String, String> queryToMap(String query) {
        Map<String, String> result = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            for (String param : query.split("&")) {
                String[] entry = param.split("=");
                if (entry.length > 1) {
                    result.put(entry[0], entry[1]);
                } else {
                    result.put(entry[0], "");
                }
            }
        }
        return result;
    }
    
    public static void main(String[] args) {
        try {
            database.DatabaseConnection.initializeDatabase();
            AlunoAPI api = new AlunoAPI();
            api.iniciar();
        } catch (IOException e) {
            System.err.println("Erro ao iniciar API: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
