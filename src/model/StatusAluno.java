package model;

/**
 * Enum que representa os possíveis status de um aluno
 */
public enum StatusAluno {
    CURSANDO("Cursando"),
    APROVADO("Aprovado"),
    RECUPERACAO("Recuperação"),
    REPROVADO("Reprovado");
    
    private final String descricao;
    
    StatusAluno(String descricao) {
        this.descricao = descricao;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    @Override
    public String toString() {
        return descricao;
    }
}
