
import javax.swing.*;
import java.awt.*;

public class TelaCadastroLivro extends JDialog {

    private final LivroDAO dao = new LivroDAO();

    private final JTextField campoTitulo = new JTextField(20);
    private final JTextField campoAutor = new JTextField(20);
    private final JTextField campoAno = new JTextField(8);

    public TelaCadastroLivro(JFrame telaPrincipal) {

        super(telaPrincipal, "Cadastro de Livro", true);

        setSize(400, 280);
        setLocationRelativeTo(telaPrincipal);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new GridLayout(4, 2, 10, 10));
        painel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        painel.add(new JLabel("Título:"));
        painel.add(campoTitulo);

        painel.add(new JLabel("Autor:"));
        painel.add(campoAutor);

        painel.add(new JLabel("Ano:"));
        painel.add(campoAno);

        JButton botaoSalvar = new JButton("Salvar");
        JButton botaoCancelar = new JButton("Cancelar");

        painel.add(botaoSalvar);
        painel.add(botaoCancelar);

        add(painel);

        botaoSalvar.addActionListener(e -> salvar());

        botaoCancelar.addActionListener(e -> dispose());
    }

    private void salvar() {

        String titulo = campoTitulo.getText().trim();
        String autor = campoAutor.getText().trim();

        int ano;

        try {
            ano = Integer.parseInt(campoAno.getText().trim());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "O ano deve ser um número inteiro."
            );
            return;
        }

        try {
            ValidadorLivro.validar(titulo, autor, ano);

            boolean salvo = dao.adicionarLivro(
                titulo,
                autor,
                ano
            );

            if (salvo) {
                JOptionPane.showMessageDialog(
                    this,
                    "Livro cadastrado."
                );

                dispose();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível cadastrar o livro."
                );
            }

        } catch (LivroInvalidoException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                this,
                "Erro ao cadastrar livro: " + e.getMessage()
            );
        }
    }
}
