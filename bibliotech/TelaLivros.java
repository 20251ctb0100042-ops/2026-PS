

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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

        getContentPane().setBackground(
            new Color(240, 232, 250)
        );

        // Título
        JLabel titulo = new JLabel(
            "BiblioTech | Gerenciamento de Livros"
        );

        titulo.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        titulo.setForeground(new Color(100, 50, 150));

        titulo.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 5, 15)
        );

        // Modelo da tabela
        modelo = new DefaultTableModel(
            new Object[]{"ID", "Capa", "Título", "Autor", "Ano"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int coluna) {
                return Object.class;
            }
        };

        tabela = new JTable(modelo);

        // Aparência da tabela
        tabela.setRowHeight(85);
        tabela.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        tabela.setBackground(new Color(250, 247, 255));
        tabela.setForeground(new Color(40, 30, 50));

        tabela.setSelectionBackground(
            new Color(210, 190, 230)
        );

        tabela.setSelectionForeground(Color.BLACK);
        tabela.setGridColor(new Color(220, 210, 230));
        tabela.setShowGrid(true);

        tabela.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        tabela.getTableHeader().setBackground(
            new Color(100, 50, 150)
        );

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

        rolagem.getViewport().setBackground(
            new Color(250, 247, 255)
        );

        add(rolagem, BorderLayout.CENTER);

        // Painel de controles
        JPanel painelControles = new JPanel(
            new GridLayout(2, 1, 5, 5)
        );

        painelControles.setBackground(
            new Color(240, 232, 250)
        );

        painelControles.setBorder(
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        // Busca por ID
        JPanel linhaId = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        linhaId.setBackground(new Color(240, 232, 250));

        JButton buscarId = new JButton("Buscar por ID");

        linhaId.add(new JLabel("ID:"));
        linhaId.add(campoId);
        linhaId.add(buscarId);

        // Busca por título
        JPanel linhaTitulo = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        linhaTitulo.setBackground(
            new Color(240, 232, 250)
        );

        JButton buscarTitulo = new JButton("Buscar por título");
        JButton atualizar = new JButton("Atualizar listagem");
        JButton mostrarTodos = new JButton("Mostrar todos");
        JButton botaoCapa = new JButton("Selecionar capa");

        linhaTitulo.add(new JLabel("Título:"));
        linhaTitulo.add(campoTitulo);
        linhaTitulo.add(buscarTitulo);
        linhaTitulo.add(atualizar);
        linhaTitulo.add(mostrarTodos);
        linhaTitulo.add(botaoCapa);

        painelControles.add(linhaId);
        painelControles.add(linhaTitulo);

        JPanel painelSuperior = new JPanel(
            new BorderLayout()
        );

        painelSuperior.setBackground(
            new Color(240, 232, 250)
        );

        painelSuperior.add(titulo, BorderLayout.NORTH);
        painelSuperior.add(painelControles, BorderLayout.SOUTH);

        add(painelSuperior, BorderLayout.NORTH);

        // Ações dos botões
        buscarId.addActionListener(e -> buscarLivro());

        buscarTitulo.addActionListener(e -> buscarPorTitulo());

        campoTitulo.addActionListener(e -> buscarPorTitulo());

        atualizar.addActionListener(e -> carregarLivros());

        mostrarTodos.addActionListener(e -> carregarLivros());

        botaoCapa.addActionListener(e -> selecionarCapa());

        // Rodapé
        status.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        status.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        status.setForeground(new Color(100, 50, 150));
        status.setBackground(new Color(240, 232, 250));
        status.setOpaque(true);

        add(status, BorderLayout.SOUTH);

        carregarLivros();
    }

    // Carrega todos os livros
    private void carregarLivros() {

        modelo.setRowCount(0);

        List<Livro> livros = dao.listarLivros();

        for (Livro livro : livros) {
            adicionarLinha(livro);
        }

        status.setText(
            "Livros apresentados: " + livros.size()
        );
    }

    // Adiciona o livro e sua capa na tabela
    private void adicionarLinha(Livro livro) {

        Object imagem = "Sem capa";

        String caminho = livro.getCapa();

        if (caminho != null && !caminho.trim().isEmpty()) {

            try {
                Path arquivo = Paths.get(caminho);

                if (Files.exists(arquivo)) {
                    ImageIcon icone = new ImageIcon(
                        arquivo.toString()
                    );

                    if (icone.getIconWidth() > 0) {
                        imagem = icone;
                    }
                }

            } catch (Exception e) {
                System.out.println(
                    "Erro ao carregar capa: " + e.getMessage()
                );
            }
        }

        modelo.addRow(new Object[]{
            livro.getId(),
            imagem,
            livro.getTitulo(),
            livro.getAutor(),
            livro.getAno()
        });
    }

    // Busca por ID
    private void buscarLivro() {

        String texto = campoId.getText().trim();

        int id;

        try {
            id = Integer.parseInt(texto);

            if (id <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Informe um ID inteiro positivo.",
                "Entrada inválida",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Livro livro = dao.buscarLivroPorId(id);

        modelo.setRowCount(0);

        if (livro == null) {

            status.setText(
                "Nenhum livro encontrado para o ID " + id
            );

            JOptionPane.showMessageDialog(
                this,
                "Livro não encontrado."
            );

        } else {

            adicionarLinha(livro);

            status.setText(
                "Livro encontrado: " + livro.getTitulo()
            );
        }
    }

    // Busca pelo título
    private void buscarPorTitulo() {

        String titulo = campoTitulo.getText().trim();

        if (titulo.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Digite o título do livro.",
                "Campo obrigatório",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        List<Livro> livros =
            dao.buscarLivrosPorTitulo(titulo);

        modelo.setRowCount(0);

        for (Livro livro : livros) {
            adicionarLinha(livro);
        }

        status.setText(
            "Livros encontrados: " + livros.size()
        );

        if (livros.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Nenhum livro encontrado."
            );
        }
    }

    // Seleciona e salva a capa
    private void selecionarCapa() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Selecione um livro na tabela."
            );

            return;
        }

        int linhaModelo =
            tabela.convertRowIndexToModel(linha);

        int id = (int) modelo.getValueAt(
            linhaModelo, 0
        );

        JFileChooser seletor = new JFileChooser();

        seletor.setDialogTitle(
            "Selecione a capa do livro"
        );

        seletor.setFileFilter(
            new FileNameExtensionFilter(
                "Imagens JPG e PNG",
                "jpg", "jpeg", "png"
            )
        );

        if (seletor.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destino = null;

        try {

            String caminho = ImagemLivro.salvar(
                seletor.getSelectedFile().toPath(),
                id
            );

            destino = Paths.get(caminho);

            boolean atualizado =
                dao.atualizarCapa(id, caminho);

            if (!atualizado) {

                Files.deleteIfExists(destino);

                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível atualizar o livro."
                );

                return;
            }

            carregarLivros();

            JOptionPane.showMessageDialog(
                this,
                "Capa salva com sucesso!"
            );

        } catch (Exception ex) {

            if (destino != null) {
                try {
                    Files.deleteIfExists(destino);
                } catch (java.io.IOException ignorado) {
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Erro ao salvar capa: " + ex.getMessage()
            );
        }
    }

    // Apresenta as capas na tabela
    private class RenderizadorCapa
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
            JTable tabela,
            Object valor,
            boolean selecionado,
            boolean foco,
            int linha,
            int coluna
        ) {

            JLabel label =
                (JLabel) super.getTableCellRendererComponent(
                    tabela, "", selecionado, foco, linha, coluna
                );

            label.setHorizontalAlignment(
                SwingConstants.CENTER
            );

            label.setVerticalAlignment(
                SwingConstants.CENTER
            );

            label.setBackground(
                selecionado
                    ? tabela.getSelectionBackground()
                    : tabela.getBackground()
            );

            if (valor instanceof ImageIcon) {

                ImageIcon imagem = (ImageIcon) valor;

                Image redimensionada =
                    imagem.getImage().getScaledInstance(
                        55, 70, Image.SCALE_SMOOTH
                    );

                label.setIcon(new ImageIcon(redimensionada));
                label.setText("");

            } else {

                label.setIcon(null);
                label.setText("Sem capa");

                label.setForeground(
                    selecionado
                        ? Color.WHITE
                        : new Color(100, 50, 150)
                );
            }

            return label;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new TelaLivros().setVisible(true);
        });
    }
}
