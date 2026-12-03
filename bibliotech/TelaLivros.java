
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class TelaLivros extends JFrame {

    private final LivroDAO dao = new LivroDAO();

    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoId = new JTextField(6);
    private final JTextField campoTitulo = new JTextField(15);

    private final JLabel status = new JLabel("Pronto.");

    public TelaLivros() {

        setTitle("BiblioTech - Gerenciamento de Livros");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(new Color(240, 232, 250));

        JLabel titulo = new JLabel("BiblioTech | Gerenciamento de Livros");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(100, 50, 150));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Capa", "Título", "Autor", "Ano"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        tabela.setRowHeight(85);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabela.setBackground(new Color(250, 247, 255));
        tabela.setForeground(new Color(40, 30, 50));
        tabela.setSelectionBackground(new Color(210, 190, 230));
        tabela.setSelectionForeground(Color.BLACK);
        tabela.setGridColor(new Color(220, 210, 230));
        tabela.setShowGrid(true);

        tabela.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );
        tabela.getTableHeader().setBackground(new Color(100, 50, 150));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setReorderingAllowed(false);

        tabela.getColumnModel().getColumn(1)
            .setCellRenderer(new RenderizadorCapa());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(new Color(250, 247, 255));

        add(rolagem, BorderLayout.CENTER);

        // Controles
        JPanel painelControles = new JPanel(new GridLayout(2, 1, 5, 5));
        painelControles.setBackground(new Color(240, 232, 250));
        painelControles.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        // Linha de busca por ID
        JPanel linhaId = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaId.setBackground(new Color(240, 232, 250));

        JButton buscarId = new JButton("Buscar por ID");

        linhaId.add(new JLabel("ID:"));
        linhaId.add(campoId);
        linhaId.add(buscarId);

        // Linha de busca por título
        JPanel linhaTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaTitulo.setBackground(new Color(240, 232, 250));

        JButton buscarTitulo = new JButton("Buscar por título");
        JButton atualizar = new JButton("Atualizar listagem");
        JButton mostrarTodos = new JButton("Mostrar todos");
        JButton botaoCapa = new JButton("Selecionar capa");
        JButton botaoNovoLivro = new JButton("Novo livro");

        linhaTitulo.add(new JLabel("Título:"));
        linhaTitulo.add(campoTitulo);
        linhaTitulo.add(buscarTitulo);
        linhaTitulo.add(atualizar);
        linhaTitulo.add(mostrarTodos);
        linhaTitulo.add(botaoCapa);
        linhaTitulo.add(botaoNovoLivro);

        painelControles.add(linhaId);
        painelControles.add(linhaTitulo);

        // Painel inferior para controles e status
        JPanel painelInferior = new JPanel(new BorderLayout());
        painelInferior.setBackground(new Color(240, 232, 250));

        painelInferior.add(painelControles, BorderLayout.CENTER);

        status.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 8, 10)
        );
        status.setForeground(new Color(100, 50, 150));

        painelInferior.add(status, BorderLayout.SOUTH);

        add(painelInferior, BorderLayout.SOUTH);

        // Ações dos botões
        buscarId.addActionListener(e -> buscarLivro());
        buscarTitulo.addActionListener(e -> buscarPorTitulo());
        atualizar.addActionListener(e -> carregarLivros());

        mostrarTodos.addActionListener(e -> {
            campoId.setText("");
            campoTitulo.setText("");
            carregarLivros();
        });

        botaoCapa.addActionListener(e -> selecionarCapa());

        botaoNovoLivro.addActionListener(e -> novoLivro());

        carregarLivros();
    }

    // Abrir cadastro de livro
    private void novoLivro() {
        TelaCadastroLivro cadastro = new TelaCadastroLivro(this);
        cadastro.setVisible(true);
        carregarLivros();
    }

    // Carregar livros
    private void carregarLivros() {

        try {

            List<Livro> livros = dao.listarLivros();

            modelo.setRowCount(0);

            for (Livro livro : livros) {
                adicionarLinha(livro);
            }

            status.setText("Livros encontrados: " + livros.size());

        } catch (PersistenciaException e) {

            status.setText("Erro ao consultar o banco.");

            System.err.println(e.getMessage());
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível carregar os livros. " +
                "Verifique a conexão com o MariaDB.",
                "Erro de conexão",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Adicionar livro à tabela
    private void adicionarLinha(Livro livro) {

        Object capa = "Sem capa";

        if (livro.getCapa() != null
                && !livro.getCapa().isBlank()) {

            Path caminho = Path.of(livro.getCapa());

            if (Files.exists(caminho)) {

                ImageIcon imagem = new ImageIcon(livro.getCapa());

                Image imagemRedimensionada = imagem.getImage()
                    .getScaledInstance(60, 75, Image.SCALE_SMOOTH);

                capa = new ImageIcon(imagemRedimensionada);
            }
        }

        modelo.addRow(new Object[]{
            livro.getId(),
            capa,
            livro.getTitulo(),
            livro.getAutor(),
            livro.getAno()
        });
    }

    // Buscar por ID
    private void buscarLivro() {

        String texto = campoId.getText().trim();

        int id;

        try {

            id = Integer.parseInt(texto);

            if (id <= 0) {
                throw new IllegalArgumentException(
                    "O ID deve ser positivo."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Informe um número inteiro válido.",
                "ID inválido",
                JOptionPane.WARNING_MESSAGE
            );

            return;

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "ID inválido",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Consultar o banco antes de limpar a tabela.
        Livro livro;

        try {

            livro = dao.buscarLivroPorId(id);

        } catch (PersistenciaException e) {

            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível buscar o livro. Verifique a conexão com o MariaDB.",
                "Erro de conexão",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Só limpa a tabela se a consulta funcionar.
        modelo.setRowCount(0);

        if (livro != null) {

            adicionarLinha(livro);
            status.setText("Livro encontrado.");

        } else {

            status.setText("Nenhum livro encontrado.");

            JOptionPane.showMessageDialog(
                this,
                "Nenhum livro encontrado com esse ID.",
                "Busca",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Buscar por título
    private void buscarPorTitulo() {

        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Digite um título para buscar.",
                "Busca",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Consultar o banco antes de limpar a tabela.
        List<Livro> livros;

        try {

            livros = dao.buscarLivrosPorTitulo(titulo);

        } catch (PersistenciaException e) {

            status.setText("Erro ao consultar o banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível buscar os livros. Verifique a conexão com o MariaDB.",
                "Erro de conexão",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Só limpa a tabela se a consulta funcionar.
        modelo.setRowCount(0);

        for (Livro livro : livros) {
            adicionarLinha(livro);
        }

        status.setText("Resultados encontrados: " + livros.size());

        if (livros.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Nenhum livro encontrado.",
                "Busca",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Selecionar e salvar capa
    private void selecionarCapa() {

        String texto = campoId.getText().trim();

        int id;

        try {

            id = Integer.parseInt(texto);

            if (id <= 0) {
                throw new IllegalArgumentException(
                    "O ID deve ser positivo."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Informe um número inteiro válido no campo ID.",
                "ID inválido",
                JOptionPane.WARNING_MESSAGE
            );

            return;

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "ID inválido",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JFileChooser seletor = new JFileChooser();

        seletor.setFileFilter(
            new FileNameExtensionFilter(
                "Imagens JPG e PNG",
                "jpg", "jpeg", "png"
            )
        );

        int resultado = seletor.showOpenDialog(this);

        if (resultado != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path origem = seletor.getSelectedFile().toPath();
        String caminho = null;

        try {

            caminho = ImagemLivro.salvar(origem, id);

            boolean atualizado = dao.atualizarCapa(id, caminho);

            if (!atualizado) {

                Files.deleteIfExists(Path.of(caminho));

                JOptionPane.showMessageDialog(
                    this,
                    "Livro não encontrado para atualizar a capa.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            JOptionPane.showMessageDialog(
                this,
                "Capa salva com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE
            );

            carregarLivros();

        } catch (IOException e) {

            status.setText("Erro ao salvar a imagem.");

            System.err.println(e.getMessage());
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível salvar a imagem.",
                "Erro",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (PersistenciaException e) {

            if (caminho != null) {
                try {
                    Files.deleteIfExists(Path.of(caminho));
                } catch (IOException erroArquivo) {
                    erroArquivo.printStackTrace();
                }
            }

            status.setText("Erro ao atualizar a capa no banco.");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível atualizar a capa no banco de dados.",
                "Erro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Renderizador das capas
    private class RenderizadorCapa
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable tabela,
                Object valor,
                boolean selecionado,
                boolean foco,
                int linha,
                int coluna) {

            JLabel label = new JLabel();
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setVerticalAlignment(JLabel.CENTER);

            if (valor instanceof ImageIcon) {

                label.setIcon((ImageIcon) valor);
                label.setText("");

            } else {

                label.setIcon(null);
                label.setText("Sem capa");
            }

            if (selecionado) {
                label.setBackground(tabela.getSelectionBackground());
                label.setForeground(tabela.getSelectionForeground());
            } else {
                label.setBackground(tabela.getBackground());
                label.setForeground(tabela.getForeground());
            }

            label.setOpaque(true);

            return label;
        }
    }

    // Executar janela
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new TelaLivros().setVisible(true);
        });
    }
}
