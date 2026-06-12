package ui.telas;

import dao.ProfissionalSaudeDAO;
import model.ProfissionalSaude;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TelaProfissionalSaude extends JFrame {

    // ------------------------------------------------------------------ //
    //  COMPONENTES
    // ------------------------------------------------------------------ //
    private JTable            tabela;
    private DefaultTableModel modeloTabela;
    private List<ProfissionalSaude> profissionais;

    // campos formulário
    private JTextField txtNome;
    private JTextField txtEspecialidade;
    private JTextField txtRegistro;

    // profissional em edição
    private ProfissionalSaude profEmEdicao = null;

    private static final String[] COLUNAS = {
            "ID", "Nome", "Especialidade", "Registro"
    };

    // ------------------------------------------------------------------ //
    //  CONSTRUTOR
    // ------------------------------------------------------------------ //
    public TelaProfissionalSaude() {
        super("Profissionais de Saúde");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        construirTitulo();
        construirCentro();
        construirRodape();

        carregarTabela();
    }

    // ------------------------------------------------------------------ //
    //  TÍTULO
    // ------------------------------------------------------------------ //
    private void construirTitulo() {
        JLabel titulo = new JLabel(
                "  👨‍⚕️ Profissionais de Saúde Cadastrados",
                SwingConstants.LEFT);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        add(titulo, BorderLayout.NORTH);
    }

    // ------------------------------------------------------------------ //
    //  CENTRO — tabela + formulário
    // ------------------------------------------------------------------ //
    private void construirCentro() {
        JSplitPane split =
                new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(460);
        split.setResizeWeight(0.55);

        // ---- tabela ----
        modeloTabela = new DefaultTableModel(COLUNAS, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(90);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormulario();
        });

        split.setLeftComponent(new JScrollPane(tabela));

        // ---- formulário ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder(
                "Dados do Profissional"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(8, 8, 8, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        txtNome          = new JTextField(25);
        txtEspecialidade = new JTextField(20);
        txtRegistro      = new JTextField(15);
        txtRegistro.setToolTipText("CRM, COREN, CRF, etc.");

        int row = 0;

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        form.add(new JLabel("Nome: *"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        form.add(txtNome, gc);
        row++;

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        form.add(new JLabel("Especialidade:"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        form.add(txtEspecialidade, gc);
        row++;

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        form.add(new JLabel("Registro:"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        form.add(txtRegistro, gc);
        row++;

        // botões
        JPanel btnPanel =
                new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnNovo    = new JButton("➕ Novo");
        JButton btnSalvar  = new JButton("💾 Salvar");
        JButton btnExcluir = new JButton("🗑️ Excluir");

        btnPanel.add(btnNovo);
        btnPanel.add(btnSalvar);
        btnPanel.add(btnExcluir);

        gc.gridx = 0; gc.gridy = row;
        gc.gridwidth = 2;
        form.add(btnPanel, gc);
        row++;

        // nota
        JLabel nota = new JLabel("  * Campos obrigatórios");
        nota.setForeground(Color.GRAY);
        nota.setFont(new Font("SansSerif", Font.ITALIC, 11));
        gc.gridy = row;
        form.add(nota, gc);

        btnNovo.addActionListener(e    -> limparFormulario());
        btnSalvar.addActionListener(e  -> salvar());
        btnExcluir.addActionListener(e -> excluir());

        split.setRightComponent(form);
        add(split, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ //
    //  RODAPÉ
    // ------------------------------------------------------------------ //
    private void construirRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());
        rodape.add(btnFechar);
        add(rodape, BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------ //
    //  CARREGAR TABELA
    // ------------------------------------------------------------------ //
    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        try {
            profissionais =
                    new ProfissionalSaudeDAO().listarTodos();
            for (ProfissionalSaude p : profissionais) {
                modeloTabela.addRow(new Object[]{
                        p.getId(),
                        p.getNome(),
                        p.getEspecialidade() != null
                                ? p.getEspecialidade() : "",
                        p.getRegistro() != null
                                ? p.getRegistro() : ""
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  PREENCHER FORMULÁRIO
    // ------------------------------------------------------------------ //
    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha == -1 || profissionais == null) {
            profEmEdicao = null;
            return;
        }
        profEmEdicao = profissionais.get(linha);
        txtNome.setText(profEmEdicao.getNome());
        txtEspecialidade.setText(
                profEmEdicao.getEspecialidade() != null
                        ? profEmEdicao.getEspecialidade() : "");
        txtRegistro.setText(
                profEmEdicao.getRegistro() != null
                        ? profEmEdicao.getRegistro() : "");
    }

    // ------------------------------------------------------------------ //
    //  LIMPAR FORMULÁRIO
    // ------------------------------------------------------------------ //
    private void limparFormulario() {
        profEmEdicao = null;
        txtNome.setText("");
        txtEspecialidade.setText("");
        txtRegistro.setText("");
        tabela.clearSelection();
    }

    // ------------------------------------------------------------------ //
    //  SALVAR
    // ------------------------------------------------------------------ //
    private void salvar() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Informe o nome do profissional.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocus();
            return;
        }

        try {
            ProfissionalSaudeDAO dao = new ProfissionalSaudeDAO();
            ProfissionalSaude p =
                    profEmEdicao != null ? profEmEdicao
                            : new ProfissionalSaude();

            p.setNome(nome);
            p.setEspecialidade(
                    txtEspecialidade.getText().trim().isEmpty()
                            ? null : txtEspecialidade.getText().trim());
            p.setRegistro(
                    txtRegistro.getText().trim().isEmpty()
                            ? null : txtRegistro.getText().trim());

            if (profEmEdicao == null) {
                dao.inserir(p);
                JOptionPane.showMessageDialog(this,
                        "Profissional cadastrado com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.atualizar(p);
                JOptionPane.showMessageDialog(this,
                        "Profissional atualizado com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }

            limparFormulario();
            carregarTabela();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  EXCLUIR
    // ------------------------------------------------------------------ //
    private void excluir() {
        if (profEmEdicao == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um profissional para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
                "Excluir o profissional:\n" + profEmEdicao.getNome() + "?\n\n" +
                        "⚠️ Não é possível excluir profissionais com consultas vinculadas.",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (conf != JOptionPane.YES_OPTION) return;

        try {
            new ProfissionalSaudeDAO().deletar(profEmEdicao.getId());
            JOptionPane.showMessageDialog(this,
                    "Profissional removido com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao excluir: " + ex.getMessage() +
                            "\n(Verifique se há consultas vinculadas.)",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}