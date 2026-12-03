
public class TesteCorrecoes {

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        int passaram = 0;
        int falharam = 0;

        // P1 - Livro da listagem nasce disponível
        try {
            java.util.List<Livro> livros = dao.listarLivros();

            if (!livros.isEmpty() &&
                    livros.get(0).estaDisponivel()) {

                System.out.println(
                    "OK      P1 livro da listagem nasce disponivel"
                );
                passaram++;

            } else {
                System.out.println(
                    "FALHOU  P1 livro da listagem nasce disponivel"
                );
                falharam++;
            }

        } catch (Exception e) {
            System.out.println("FALHOU P1 listagem: " + e.getMessage());
            falharam++;
        }

        // P1 - Livro da busca por ID nasce disponível
        try {
            java.util.List<Livro> livros = dao.listarLivros();

            if (!livros.isEmpty()) {

                Livro livro = dao.buscarLivroPorId(
                    livros.get(0).getId()
                );

                if (livro != null && livro.estaDisponivel()) {
                    System.out.println(
                        "OK      P1 livro da busca por id nasce disponivel"
                    );
                    passaram++;

                } else {
                    System.out.println(
                        "FALHOU  P1 livro da busca por id nasce disponivel"
                    );
                    falharam++;
                }

            } else {
                System.out.println("FALHOU P1 nenhum livro cadastrado");
                falharam++;
            }

        } catch (Exception e) {
            System.out.println("FALHOU P1 busca: " + e.getMessage());
            falharam++;
        }

        // P3 - Cadastro válido e salvo
        String tituloTeste = "Livro de teste da Aula 47";
        boolean cadastrado = false;
        int idCadastrado = -1;

        try {
            cadastrado = dao.adicionarLivro(
                tituloTeste,
                "Autor de Teste",
                2020
            );

            if (cadastrado) {
                System.out.println(
                    "OK      P3 cadastro valido e salvo"
                );
                passaram++;

            } else {
                System.out.println(
                    "FALHOU  P3 cadastro valido e salvo"
                );
                falharam++;
            }

        } catch (Exception e) {
            System.out.println("FALHOU P3 cadastro: " + e.getMessage());
            falharam++;
        }

        // P3 - Livro aparece na busca por título
        try {
            java.util.List<Livro> encontrados =
                dao.buscarLivrosPorTitulo(tituloTeste);

            if (cadastrado && !encontrados.isEmpty()) {

                idCadastrado = encontrados.get(0).getId();

                System.out.println(
                    "OK      P3 livro cadastrado aparece na busca por titulo"
                );
                passaram++;

            } else {
                System.out.println(
                    "FALHOU  P3 livro cadastrado aparece na busca por titulo"
                );
                falharam++;
            }

        } catch (Exception e) {
            System.out.println("FALHOU P3 busca: " + e.getMessage());
            falharam++;
        }

        // P3 - Apagar o livro criado pelo teste
        try {
            boolean excluido = idCadastrado > 0 &&
                dao.excluirLivro(idCadastrado);

            if (excluido) {
                System.out.println(
                    "OK      P3 o teste limpou o que criou"
                );
                passaram++;

            } else {
                System.out.println(
                    "FALHOU  P3 o teste limpou o que criou"
                );
                falharam++;
            }

        } catch (Exception e) {
            System.out.println("FALHOU P3 exclusão: " + e.getMessage());
            falharam++;
        }

        System.out.println();
        System.out.println(
            passaram + " passaram, " + falharam + " falharam."
        );
    }
}
