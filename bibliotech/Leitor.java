
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : Leitor.java
 * Autor     : Luiz Henrique
 * Descricao : Leitor e um tipo de Usuario.
 */

public class Leitor extends Usuario {

    private int id;
    private int limiteEmprestimos;
    private int livrosEmMaos;

    // Construtor original.
    public Leitor(
        String nome,
        String matricula,
        int limiteEmprestimos
    ) {
        super(nome, matricula);
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    // Novo construtor: recebe também o ID do banco.
    public Leitor(
        int id,
        String nome,
        String matricula,
        int limiteEmprestimos
    ) {
        this(nome, matricula, limiteEmprestimos);
        this.id = id;
    }

    // Retorna o ID.
    public int getId() {
        return id;
    }

    public int getLimiteEmprestimos() {
        return limiteEmprestimos;
    }

    public int getLivrosEmMaos() {
        return livrosEmMaos;
    }

    public boolean podePegarEmprestado() {
        return livrosEmMaos < limiteEmprestimos;
    }

    public void pegouLivro() {
        livrosEmMaos++;
    }

    public void devolveuLivro() {
        livrosEmMaos--;
    }

    @Override
    public String toString() {
        return "Leitor " + getNome()
                + " (" + getMatricula()
                + ") - " + livrosEmMaos
                + " de " + limiteEmprestimos
                + " livros";
    }
}
