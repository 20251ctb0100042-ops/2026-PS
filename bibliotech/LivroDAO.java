
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    // Cadastrar livro
    public boolean adicionarLivro(
            String titulo,
            String autor,
            int ano) {

        try {
            ValidadorLivro.validar(titulo, autor, ano);

        } catch (LivroInvalidoException e) {
            System.out.println(
                "Livro inválido: " + e.getMessage()
            );
            return false;
        }

        String sql =
            "INSERT INTO livros (titulo, autor, ano) " +
            "VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível adicionar o livro.", e
            );
        }
    }

    // Atualizar livro
    public boolean atualizarLivro(
            int id,
            String titulo,
            String autor,
            int ano) {

        try {
            ValidadorLivro.validar(titulo, autor, ano);

        } catch (LivroInvalidoException e) {
            System.out.println(
                "Livro inválido: " + e.getMessage()
            );
            return false;
        }

        String sql =
            "UPDATE livros SET titulo = ?, autor = ?, ano = ? " +
            "WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);
            comando.setInt(4, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível atualizar o livro.", e
            );
        }
    }

    // Excluir livro
    public boolean excluirLivro(int id) {

        String sql =
            "DELETE FROM livros WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível excluir o livro.", e
            );
        }
    }

    // Listar todos os livros
    public List<Livro> listarLivros() {

        List<Livro> livros = new ArrayList<>();

        String sql =
            "SELECT id, titulo, autor, ano, capa " +
            "FROM livros ORDER BY titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                livros.add(mapearLivro(resultado));
            }

            return livros;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível consultar os livros.", e
            );
        }
    }

    // Buscar livro por ID
    public Livro buscarLivroPorId(int id) {

        String sql =
            "SELECT id, titulo, autor, ano, capa " +
            "FROM livros WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return mapearLivro(resultado);
                }

                // Consulta funcionou, mas o livro não existe.
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível buscar o livro por ID.", e
            );
        }
    }

    // Buscar livros por título
    public List<Livro> buscarLivrosPorTitulo(
            String titulo) {

        List<Livro> livros = new ArrayList<>();

        String sql =
            "SELECT id, titulo, autor, ano, capa " +
            "FROM livros WHERE titulo LIKE ? " +
            "ORDER BY titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setString(1, "%" + titulo + "%");

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {
                    livros.add(mapearLivro(resultado));
                }

                // Consulta funcionou, mesmo que não encontre livros.
                return livros;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível buscar livros por título.", e
            );
        }
    }

    // Atualizar caminho da capa
    public boolean atualizarCapa(
            int id,
            String caminho) {

        String sql =
            "UPDATE livros SET capa = ? WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setString(1, caminho);
            comando.setInt(2, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível atualizar a capa.", e
            );
        }
    }

    // Transformar resultado do banco em objeto Livro
    private Livro mapearLivro(ResultSet resultado)
            throws SQLException {

        Livro livro = new Livro(
            resultado.getInt("id"),
            resultado.getString("titulo"),
            resultado.getString("autor"),
            resultado.getInt("ano")
        );

        livro.setCapa(resultado.getString("capa"));

        return livro;
    }
}
