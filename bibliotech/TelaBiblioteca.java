import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.*;

public class TelaBiblioteca extends JFrame {

    private Biblioteca biblioteca;
    private JTextField campoTitulo;
    private JTextField campoMatricula;
    private JTextArea areaAcervo;

    private final Color ROXO = new Color(75, 45, 120);
    private final Color ROXO_CLARO = new Color(240, 234, 250);
    private final Color BRANCO = Color.WHITE;

    public TelaBiblioteca(Biblioteca biblioteca) {

        this.biblioteca = biblioteca;

        setTitle("BiblioTech - Sistema de Biblioteca");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        getContentPane().setBackground(ROXO_CLARO);

        // Título da tela
        JLabel titulo = new JLabel(
            "BIBLIOTECH - GERENCIAMENTO DA BIBLIOTECA",
            SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(BRANCO);
        titulo.setOpaque(true);
        titulo.setBackground(ROXO);
        titulo.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        add(titulo, BorderLayout.NORTH);

        // Campos de preenchimento
        JPanel campos = new JPanel(
            new GridLayout(2, 2, 10, 10)
        );

        campos.setBackground(ROXO_CLARO);
        campos.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        campoTitulo = new JTextField();
        campoMatricula = new JTextField();

        JLabel labelTitulo = new JLabel("Título do livro:");
        JLabel labelMatricula = new JLabel("Matrícula do leitor:");

        labelTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        labelMatricula.setFont(new Font("Arial", Font.BOLD, 14));

        campos.add(labelTitulo);
        campos.add(campoTitulo);
        campos.add(labelMatricula);
        campos.add(campoMatricula);

        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBackground(ROXO_CLARO);
        painelSuperior.add(campos, BorderLayout.CENTER);

        add(painelSuperior, BorderLayout.PAGE_START);

        // Área do acervo
        areaAcervo = new JTextArea();
        areaAcervo.setEditable(false);
        areaAcervo.setLineWrap(true);
        areaAcervo.setWrapStyleWord(true);
        areaAcervo.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaAcervo.setBackground(BRANCO);
        areaAcervo.setForeground(ROXO);
        areaAcervo.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JScrollPane rolagem = new JScrollPane(areaAcervo);
        rolagem.setBorder(
            BorderFactory.createTitledBorder("Acervo da Biblioteca")
        );

        JPanel painelAcervo = new JPanel(new BorderLayout());
        painelAcervo.setBackground(ROXO_CLARO);
        painelAcervo.setBorder(
            BorderFactory.createEmptyBorder(0, 20, 10, 20)
        );
        painelAcervo.add(rolagem, BorderLayout.CENTER);

        add(painelAcervo, BorderLayout.CENTER);

        // Botões
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        botoes.setBackground(ROXO_CLARO);

        JButton botaoEmprestar = new JButton("Emprestar");
        JButton botaoDevolver = new JButton("Devolver");
        JButton botaoAtualizar = new JButton("Atualizar acervo");

        personalizarBotao(botaoEmprestar);
        personalizarBotao(botaoDevolver);
        personalizarBotao(botaoAtualizar);

        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());
        botaoAtualizar.addActionListener(e -> atualizarAcervo());

        botoes.add(botaoEmprestar);
        botoes.add(botaoDevolver);
        botoes.add(botaoAtualizar);

        add(botoes, BorderLayout.SOUTH);

        atualizarAcervo();
    }

    private void personalizarBotao(JButton botao) {

        botao.setBackground(ROXO);
        botao.setForeground(BRANCO);
        botao.setFont(new Font("Arial", Font.BOLD, 13));
        botao.setFocusPainted(false);
        botao.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );
    }

    private void atualizarAcervo() {

        areaAcervo.setText(
            biblioteca.obterAcervoComoTexto()
        );

        areaAcervo.setCaretPosition(0);
    }

    private void emprestar() {

        String titulo = campoTitulo.getText().trim();
        String matricula = campoMatricula.getText().trim();

        if (titulo.isEmpty() || matricula.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Preencha o título e a matrícula."
            );

            return;
        }

        boolean deuCerto =
            biblioteca.emprestar(titulo, matricula);

        if (deuCerto) {

            JOptionPane.showMessageDialog(
                this,
                "Empréstimo realizado com sucesso."
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível realizar o empréstimo."
            );
        }

        atualizarAcervo();
    }

    private void devolver() {

        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Digite o título do livro."
            );

            return;
        }

        boolean deuCerto = biblioteca.devolver(titulo);

        if (deuCerto) {

            JOptionPane.showMessageDialog(
                this,
                "Devolução realizada com sucesso."
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível realizar a devolução."
            );
        }

        atualizarAcervo();
    }

    public static void main(String[] args) {

        Biblioteca biblioteca = new Biblioteca();

        biblioteca.cadastrarLivro(
            new Livro("Dom Casmurro", "Machado de Assis", 1899)
        );

        biblioteca.cadastrarLivro(
            new Livro("Capitães da Areia", "Jorge Amado", 1937)
        );

        biblioteca.cadastrarLeitor(
            new Leitor("Pedro Alves", "2026010", 1)
        );

        biblioteca.cadastrarLeitor(
            new Leitor("Ana Lima", "2026011", 2)
        );

        SwingUtilities.invokeLater(() -> {

            TelaBiblioteca tela =
                new TelaBiblioteca(biblioteca);

            tela.setVisible(true);
        });
    }
}