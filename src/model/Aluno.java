package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa um Aluno no sistema
 */
public class Aluno {
    private int id;
    private String nome;
    private String matricula;
    private String email;
    private LocalDate dataNascimento;
    private List<Double> notas;
    private StatusAluno status;
    private double media;
    
    // Constantes para regras de negócio
    private static final double MEDIA_APROVACAO = 7.0;
    private static final double MEDIA_RECUPERACAO = 5.0;
    
    public Aluno() {
        this.notas = new ArrayList<>();
        this.status = StatusAluno.CURSANDO;
    }
    
    public Aluno(int id, String nome, String matricula, String email, LocalDate dataNascimento) {
        this();
        this.id = id;
        this.nome = nome;
        this.matricula = matricula;
        this.email = email;
        this.dataNascimento = dataNascimento;
    }
    
    /**
     * Adiciona uma nota ao aluno
     */
    public void adicionarNota(double nota) {
        if (nota >= 0 && nota <= 10) {
            this.notas.add(nota);
            calcularMediaEStatus();
        } else {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10");
        }
    }
    
    /**
     * Calcula a média das notas e atualiza o status do aluno
     */
    public void calcularMediaEStatus() {
        if (notas.isEmpty()) {
            this.media = 0.0;
            this.status = StatusAluno.CURSANDO;
            return;
        }
        
        double soma = 0.0;
        for (Double nota : notas) {
            soma += nota;
        }
        this.media = soma / notas.size();
        
        // Atualiza status baseado na média
        if (this.media >= MEDIA_APROVACAO) {
            this.status = StatusAluno.APROVADO;
        } else if (this.media >= MEDIA_RECUPERACAO) {
            this.status = StatusAluno.RECUPERACAO;
        } else {
            this.status = StatusAluno.REPROVADO;
        }
    }
    
    /**
     * Remove uma nota pelo índice
     */
    public void removerNota(int indice) {
        if (indice >= 0 && indice < notas.size()) {
            notas.remove(indice);
            calcularMediaEStatus();
        }
    }
    
    // Getters e Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getMatricula() {
        return matricula;
    }
    
    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }
    
    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }
    
    public List<Double> getNotas() {
        return new ArrayList<>(notas);
    }
    
    public void setNotas(List<Double> notas) {
        this.notas = new ArrayList<>(notas);
        calcularMediaEStatus();
    }
    
    public StatusAluno getStatus() {
        return status;
    }
    
    public void setStatus(StatusAluno status) {
        this.status = status;
    }
    
    public double getMedia() {
        return media;
    }
    
    public void setMedia(double media) {
        this.media = media;
    }
    
    @Override
    public String toString() {
        return "Aluno{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", matricula='" + matricula + '\'' +
                ", email='" + email + '\'' +
                ", dataNascimento=" + dataNascimento +
                ", notas=" + notas +
                ", media=" + String.format("%.2f", media) +
                ", status=" + status +
                '}';
    }
}
