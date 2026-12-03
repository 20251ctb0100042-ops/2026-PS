
/*
 * Disciplina: 2026-PS
 * Projeto   : bibliotech
 * Arquivo   : TesteLeitores.java
 * Autor     : seu nome
 * Descricao : confere o cadastro de leitores (Aula 48).
 */

import java.util.List;

public class TesteLeitores {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {

        if (condicao) {
            passaram++;
            System.out.println("OK      " + requisito);
        } else {
            falharam++;
            System.out.println("FALHOU  " + requisito);
        }
    }

    public static void main(String[] args) {

        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-48";

        // Limpa um cadastro que tenha sobrado de outra execução.
        Leitor sobra = dao.buscarLeitorPorMatricula(matricula);

        if (sobra != null) {
            dao.excluirLeitor(sobra.getId());
        }

        // Teste 1: cadastrar leitor.
        verificar("RF02 cadastro de leitor e salvo",
            dao.adicionarLeitor(
                "Leitor de Teste",
                matricula,
                2
            )
        );

        // Busca o leitor cadastrado.
        Leitor doBanco = dao.buscarLeitorPorMatricula(matricula);

        // Teste 2: encontrar pela matrícula.
        verificar("RF02 leitor cadastrado aparece na busca por matricula",
            doBanco != null
        );

        // Teste 3: conferir o ID gerado pelo banco.
        verificar("RF02 leitor vem do banco com o id que o banco deu",
            doBanco != null && doBanco.getId() > 0
        );

        // Teste 4: conferir se pode pegar livro.
        verificar("RF02 leitor que vem do banco pode pegar livro",
            doBanco != null && doBanco.podePegarEmprestado()
        );

        // Teste 5: matrícula repetida deve ser recusada.
        verificar("RF02 matricula repetida e recusada",
            !dao.adicionarLeitor(
                "Outra Pessoa",
                matricula,
                3
            )
        );

        // Teste 6: conferir se aparece na listagem.
        boolean naLista = false;

        List<Leitor> leitores = dao.listarLeitores();

        for (Leitor leitor : leitores) {
            if (leitor.getMatricula().equals(matricula)) {
                naLista = true;
            }
        }

        verificar("RF02 leitor cadastrado aparece na listagem",
            naLista
        );

        // Apaga o leitor criado pelo teste.
        if (doBanco != null) {
            dao.excluirLeitor(doBanco.getId());
        }

        // Teste 7: conferir se foi apagado.
        verificar("o teste limpou o que criou",
            dao.buscarLeitorPorMatricula(matricula) == null
        );

        System.out.println();
        System.out.println(
            passaram + " passaram, " + falharam + " falharam."
        );
    }
}
