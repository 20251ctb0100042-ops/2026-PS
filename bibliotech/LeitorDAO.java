
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    // Cadastra um leitor no banco.
    public boolean adicionarLeitor(
            String nome,
            String matricula,
            int limiteEmprestimos) {

        // Confere se a matrícula já está cadastrada.
        if (buscarLeitorPorMatricula(matricula) != null) {
            return false;
        }

        String sql = "INSERT INTO leitores "
                   + "(nome, matricula, limite_emprestimos) "
                   + "VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setString(2, matricula);
            comando.setInt(3, limiteEmprestimos);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível cadastrar o leitor.", e);
        }
    }

    // Busca um leitor pela matrícula.
    public Leitor buscarLeitorPorMatricula(String matricula) {

        String sql = "SELECT id, nome, matricula, limite_emprestimos "
                   + "FROM leitores WHERE matricula = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, matricula);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return montar(resultado);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível buscar o leitor pela matrícula.", e);
        }
    }

    // Lista todos os leitores cadastrados.
    public List<Leitor> listarLeitores() {

        String sql = "SELECT id, nome, matricula, limite_emprestimos "
                   + "FROM leitores ORDER BY nome";

        List<Leitor> leitores = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                leitores.add(montar(resultado));
            }

            return leitores;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível listar os leitores.", e);
        }
    }

    // Exclui um leitor pelo ID.
    public boolean excluirLeitor(int id) {

        String sql = "DELETE FROM leitores WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível excluir o leitor.", e);
        }
    }

    // Transforma uma linha do banco em um objeto Leitor.
    private Leitor montar(ResultSet resultado) throws SQLException {

        int id = resultado.getInt("id");
        String nome = resultado.getString("nome");
        String matricula = resultado.getString("matricula");
        int limiteEmprestimos =
            resultado.getInt("limite_emprestimos");

        return new Leitor(
            id,
            nome,
            matricula,
            limiteEmprestimos
        );
    }
}
