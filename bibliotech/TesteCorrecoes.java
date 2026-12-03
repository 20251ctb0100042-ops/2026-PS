public class TesteCorrecoes {

    public static void main(String[] args) {

        LivroDAO dao = new LivroDAO();

        int passaram = 0;
        int falharam = 0;

        // Teste da listagem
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
            System.out.println(
                "FALHOU  P1 livro da listagem: " + e.getMessage()
            );
            falharam++;
        }

        // Teste da busca por ID
        try {
            java.util.List<Livro> livros = dao.listarLivros();

            if (!livros.isEmpty()) {

                int id = livros.get(0).getId();

                Livro livro = dao.buscarLivroPorId(id);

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
                System.out.println(
                    "FALHOU  P1 nenhum livro cadastrado"
                );
                falharam++;
            }

        } catch (Exception e) {
            System.out.println(
                "FALHOU  P1 busca por id: " + e.getMessage()
            );
            falharam++;
        }

        System.out.println();
        System.out.println(
            passaram + " passaram, " + falharam + " falharam."
        );
    }
}