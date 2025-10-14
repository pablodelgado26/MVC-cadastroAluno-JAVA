package view;

import controller.AlunoController;
import database.DatabaseConnection;
import model.Aluno;
import model.StatusAluno;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Interface gráfica principal do sistema de cadastro de alunos
 */
public class MainView extends JFrame {
    private AlunoController controller;
    private JTable tabelaAlunos;
    private DefaultTableModel modeloTabela;
    private JButton btnCadastrar, btnEditar, btnExcluir, btnAdicionarNota, btnAtualizar;
    private JComboBox<String> filtroStatus;
    private JLabel lblEstatisticas;
    
    public MainView() {
        this.controller = new AlunoController();
        initializeUI();
        carregarAlunos();
        
        // Fecha a conexão ao fechar a janela
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
                System.exit(0);
            }
        });
    }
    
    private void initializeUI() {
        setTitle("Sistema de Cadastro de Alunos");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Layout principal
        setLayout(new BorderLayout(10, 10));
        
        // Painel superior com botões
        JPanel painelSuperior = criarPainelSuperior();
        add(painelSuperior, BorderLayout.NORTH);
        
        // Tabela de alunos
        JPanel painelCentral = criarPainelTabela();
        add(painelCentral, BorderLayout.CENTER);
        
        // Painel inferior com estatísticas
        JPanel painelInferior = criarPainelInferior();
        add(painelInferior, BorderLayout.SOUTH);
    }
    
    private JPanel criarPainelSuperior() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        btnCadastrar = new JButton("Cadastrar Aluno");
        btnCadastrar.addActionListener(e -> abrirDialogoCadastro());
        
        btnEditar = new JButton("Editar Aluno");
        btnEditar.addActionListener(e -> abrirDialogoEdicao());
        
        btnExcluir = new JButton("Excluir Aluno");
        btnExcluir.addActionListener(e -> excluirAluno());
        
        btnAdicionarNota = new JButton("Adicionar Nota");
        btnAdicionarNota.addActionListener(e -> abrirDialogoAdicionarNota());
        
        btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> carregarAlunos());
        
        JLabel lblFiltro = new JLabel("Filtrar por Status:");
        filtroStatus = new JComboBox<>(new String[]{"Todos", "Aprovado", "Recuperação", "Reprovado", "Cursando"});
        filtroStatus.addActionListener(e -> filtrarAlunos());
        
        painel.add(btnCadastrar);
        painel.add(btnEditar);
        painel.add(btnExcluir);
        painel.add(btnAdicionarNota);
        painel.add(new JSeparator(SwingConstants.VERTICAL));
        painel.add(lblFiltro);
        painel.add(filtroStatus);
        painel.add(btnAtualizar);
        
        return painel;
    }
    
    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        String[] colunas = {"ID", "Nome", "Matrícula", "Email", "Data Nascimento", "Média", "Status"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tabelaAlunos = new JTable(modeloTabela);
        tabelaAlunos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaAlunos.getTableHeader().setReorderingAllowed(false);
        
        // Configurar largura das colunas
        tabelaAlunos.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelaAlunos.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabelaAlunos.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabelaAlunos.getColumnModel().getColumn(3).setPreferredWidth(200);
        tabelaAlunos.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabelaAlunos.getColumnModel().getColumn(5).setPreferredWidth(80);
        tabelaAlunos.getColumnModel().getColumn(6).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(tabelaAlunos);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    private JPanel criarPainelInferior() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        lblEstatisticas = new JLabel();
        atualizarEstatisticas();
        
        painel.add(lblEstatisticas);
        
        return painel;
    }
    
    private void carregarAlunos() {
        try {
            List<Aluno> alunos = controller.listarTodosAlunos();
            atualizarTabela(alunos);
            atualizarEstatisticas();
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar alunos: " + e.getMessage());
        }
    }
    
    private void filtrarAlunos() {
        try {
            String filtro = (String) filtroStatus.getSelectedItem();
            List<Aluno> alunos;
            
            if ("Todos".equals(filtro)) {
                alunos = controller.listarTodosAlunos();
            } else {
                StatusAluno status = StatusAluno.valueOf(filtro.toUpperCase().replace("Ã", "A"));
                alunos = controller.listarAlunosPorStatus(status);
            }
            
            atualizarTabela(alunos);
        } catch (SQLException e) {
            mostrarErro("Erro ao filtrar alunos: " + e.getMessage());
        }
    }
    
    private void atualizarTabela(List<Aluno> alunos) {
        modeloTabela.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Aluno aluno : alunos) {
            Object[] linha = {
                aluno.getId(),
                aluno.getNome(),
                aluno.getMatricula(),
                aluno.getEmail() != null ? aluno.getEmail() : "",
                aluno.getDataNascimento() != null ? aluno.getDataNascimento().format(formatter) : "",
                String.format("%.2f", aluno.getMedia()),
                aluno.getStatus().getDescricao()
            };
            modeloTabela.addRow(linha);
        }
    }
    
    private void atualizarEstatisticas() {
        try {
            String estatisticas = controller.obterEstatisticas();
            lblEstatisticas.setText(estatisticas);
        } catch (SQLException e) {
            lblEstatisticas.setText("Erro ao carregar estatísticas");
        }
    }
    
    private void abrirDialogoCadastro() {
        JDialog dialog = new JDialog(this, "Cadastrar Novo Aluno", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField txtNome = new JTextField(20);
        JTextField txtMatricula = new JTextField(20);
        JTextField txtEmail = new JTextField(20);
        JTextField txtDataNasc = new JTextField(20);
        
        // Nome
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Nome:*"), gbc);
        gbc.gridx = 1;
        dialog.add(txtNome, gbc);
        
        // Matrícula
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Matrícula:*"), gbc);
        gbc.gridx = 1;
        dialog.add(txtMatricula, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtEmail, gbc);
        
        // Data Nascimento
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Data Nasc. (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1;
        dialog.add(txtDataNasc, gbc);
        
        // Botões
        JPanel painelBotoes = new JPanel();
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        
        btnSalvar.addActionListener(e -> {
            try {
                String nome = txtNome.getText().trim();
                String matricula = txtMatricula.getText().trim();
                String email = txtEmail.getText().trim();
                LocalDate dataNasc = null;
                
                if (!txtDataNasc.getText().trim().isEmpty()) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    dataNasc = LocalDate.parse(txtDataNasc.getText().trim(), formatter);
                }
                
                controller.cadastrarAluno(nome, matricula, email, dataNasc);
                carregarAlunos();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Aluno cadastrado com sucesso!");
                
            } catch (DateTimeParseException ex) {
                mostrarErro("Data inválida! Use o formato dd/MM/yyyy");
            } catch (IllegalArgumentException | SQLException ex) {
                mostrarErro(ex.getMessage());
            }
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        dialog.add(painelBotoes, gbc);
        
        dialog.setVisible(true);
    }
    
    private void abrirDialogoEdicao() {
        int selectedRow = tabelaAlunos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarErro("Selecione um aluno para editar");
            return;
        }
        
        int alunoId = (int) modeloTabela.getValueAt(selectedRow, 0);
        
        try {
            Aluno aluno = controller.buscarAluno(alunoId);
            if (aluno == null) {
                mostrarErro("Aluno não encontrado");
                return;
            }
            
            JDialog dialog = new JDialog(this, "Editar Aluno", true);
            dialog.setSize(400, 300);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new GridBagLayout());
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            JTextField txtNome = new JTextField(aluno.getNome(), 20);
            JTextField txtEmail = new JTextField(aluno.getEmail() != null ? aluno.getEmail() : "", 20);
            JTextField txtDataNasc = new JTextField(20);
            
            if (aluno.getDataNascimento() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                txtDataNasc.setText(aluno.getDataNascimento().format(formatter));
            }
            
            // Nome
            gbc.gridx = 0; gbc.gridy = 0;
            dialog.add(new JLabel("Nome:*"), gbc);
            gbc.gridx = 1;
            dialog.add(txtNome, gbc);
            
            // Email
            gbc.gridx = 0; gbc.gridy = 1;
            dialog.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            dialog.add(txtEmail, gbc);
            
            // Data Nascimento
            gbc.gridx = 0; gbc.gridy = 2;
            dialog.add(new JLabel("Data Nasc. (dd/MM/yyyy):"), gbc);
            gbc.gridx = 1;
            dialog.add(txtDataNasc, gbc);
            
            // Botões
            JPanel painelBotoes = new JPanel();
            JButton btnSalvar = new JButton("Salvar");
            JButton btnCancelar = new JButton("Cancelar");
            
            btnSalvar.addActionListener(e -> {
                try {
                    String nome = txtNome.getText().trim();
                    String email = txtEmail.getText().trim();
                    LocalDate dataNasc = null;
                    
                    if (!txtDataNasc.getText().trim().isEmpty()) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        dataNasc = LocalDate.parse(txtDataNasc.getText().trim(), formatter);
                    }
                    
                    controller.atualizarAluno(alunoId, nome, email, dataNasc);
                    carregarAlunos();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Aluno atualizado com sucesso!");
                    
                } catch (DateTimeParseException ex) {
                    mostrarErro("Data inválida! Use o formato dd/MM/yyyy");
                } catch (IllegalArgumentException | SQLException ex) {
                    mostrarErro(ex.getMessage());
                }
            });
            
            btnCancelar.addActionListener(e -> dialog.dispose());
            
            painelBotoes.add(btnSalvar);
            painelBotoes.add(btnCancelar);
            
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.gridwidth = 2;
            dialog.add(painelBotoes, gbc);
            
            dialog.setVisible(true);
            
        } catch (SQLException e) {
            mostrarErro("Erro ao buscar aluno: " + e.getMessage());
        }
    }
    
    private void excluirAluno() {
        int selectedRow = tabelaAlunos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarErro("Selecione um aluno para excluir");
            return;
        }
        
        int alunoId = (int) modeloTabela.getValueAt(selectedRow, 0);
        String nomeAluno = (String) modeloTabela.getValueAt(selectedRow, 1);
        
        int confirmacao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente excluir o aluno " + nomeAluno + "?",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                controller.removerAluno(alunoId);
                carregarAlunos();
                JOptionPane.showMessageDialog(this, "Aluno excluído com sucesso!");
            } catch (SQLException e) {
                mostrarErro("Erro ao excluir aluno: " + e.getMessage());
            }
        }
    }
    
    private void abrirDialogoAdicionarNota() {
        int selectedRow = tabelaAlunos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarErro("Selecione um aluno para adicionar nota");
            return;
        }
        
        int alunoId = (int) modeloTabela.getValueAt(selectedRow, 0);
        String nomeAluno = (String) modeloTabela.getValueAt(selectedRow, 1);
        
        try {
            Aluno aluno = controller.buscarAluno(alunoId);
            if (aluno == null) {
                mostrarErro("Aluno não encontrado");
                return;
            }
            
            JDialog dialog = new JDialog(this, "Adicionar Nota - " + nomeAluno, true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));
            
            // Painel com lista de notas atuais
            JPanel painelNotas = new JPanel(new BorderLayout());
            painelNotas.setBorder(BorderFactory.createTitledBorder("Notas Atuais"));
            
            DefaultListModel<String> modeloLista = new DefaultListModel<>();
            List<Double> notas = aluno.getNotas();
            for (int i = 0; i < notas.size(); i++) {
                modeloLista.addElement(String.format("Nota %d: %.2f", i + 1, notas.get(i)));
            }
            
            JList<String> listNotas = new JList<>(modeloLista);
            JScrollPane scrollPane = new JScrollPane(listNotas);
            painelNotas.add(scrollPane, BorderLayout.CENTER);
            
            JLabel lblMedia = new JLabel(String.format("Média Atual: %.2f - Status: %s", 
                aluno.getMedia(), aluno.getStatus().getDescricao()));
            lblMedia.setFont(new Font("Arial", Font.BOLD, 14));
            painelNotas.add(lblMedia, BorderLayout.SOUTH);
            
            dialog.add(painelNotas, BorderLayout.CENTER);
            
            // Painel para adicionar nova nota
            JPanel painelNovaNota = new JPanel(new FlowLayout());
            painelNovaNota.setBorder(BorderFactory.createTitledBorder("Nova Nota"));
            
            JLabel lblNota = new JLabel("Nota (0-10):");
            JTextField txtNota = new JTextField(10);
            JButton btnAdicionar = new JButton("Adicionar");
            JButton btnRemover = new JButton("Remover Selecionada");
            JButton btnFechar = new JButton("Fechar");
            
            btnAdicionar.addActionListener(e -> {
                try {
                    double nota = Double.parseDouble(txtNota.getText().trim());
                    controller.adicionarNota(alunoId, nota);
                    
                    // Atualiza a lista
                    Aluno alunoAtualizado = controller.buscarAluno(alunoId);
                    modeloLista.clear();
                    List<Double> notasAtualizadas = alunoAtualizado.getNotas();
                    for (int i = 0; i < notasAtualizadas.size(); i++) {
                        modeloLista.addElement(String.format("Nota %d: %.2f", i + 1, notasAtualizadas.get(i)));
                    }
                    
                    lblMedia.setText(String.format("Média Atual: %.2f - Status: %s", 
                        alunoAtualizado.getMedia(), alunoAtualizado.getStatus().getDescricao()));
                    
                    txtNota.setText("");
                    carregarAlunos();
                    
                } catch (NumberFormatException ex) {
                    mostrarErro("Digite um valor numérico válido");
                } catch (IllegalArgumentException | SQLException ex) {
                    mostrarErro(ex.getMessage());
                }
            });
            
            btnRemover.addActionListener(e -> {
                int selectedIndex = listNotas.getSelectedIndex();
                if (selectedIndex == -1) {
                    mostrarErro("Selecione uma nota para remover");
                    return;
                }
                
                try {
                    controller.removerNota(alunoId, selectedIndex);
                    
                    // Atualiza a lista
                    Aluno alunoAtualizado = controller.buscarAluno(alunoId);
                    modeloLista.clear();
                    List<Double> notasAtualizadas = alunoAtualizado.getNotas();
                    for (int i = 0; i < notasAtualizadas.size(); i++) {
                        modeloLista.addElement(String.format("Nota %d: %.2f", i + 1, notasAtualizadas.get(i)));
                    }
                    
                    lblMedia.setText(String.format("Média Atual: %.2f - Status: %s", 
                        alunoAtualizado.getMedia(), alunoAtualizado.getStatus().getDescricao()));
                    
                    carregarAlunos();
                    
                } catch (SQLException ex) {
                    mostrarErro("Erro ao remover nota: " + ex.getMessage());
                }
            });
            
            btnFechar.addActionListener(e -> dialog.dispose());
            
            painelNovaNota.add(lblNota);
            painelNovaNota.add(txtNota);
            painelNovaNota.add(btnAdicionar);
            painelNovaNota.add(btnRemover);
            painelNovaNota.add(btnFechar);
            
            dialog.add(painelNovaNota, BorderLayout.SOUTH);
            
            dialog.setVisible(true);
            
        } catch (SQLException e) {
            mostrarErro("Erro ao buscar aluno: " + e.getMessage());
        }
    }
    
    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        // Inicializa o banco de dados
        DatabaseConnection.initializeDatabase();
        
        // Configura look and feel do sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Inicia a interface
        SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();
            mainView.setVisible(true);
        });
    }
}
