package ui.telas;

import dao.ExameDAO;
import dao.IdosaDAO;
import dao.PrescricaoDAO;
import dao.ProntuarioDAO;
import model.Exame;
import model.Idosa;
import model.Prescricao;
import model.Prontuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TelaProntuario extends JFrame {

    // ------------------------------------------------------------------ //
    //  COMPONENTES
    // ------------------------------------------------------------------ //
    private JComboBox<Idosa> comboIdosa;
    private Prontuario       prontuarioAtual;

    // abas
    private JTabbedPane abas;

    // aba resumo
    private JTextArea txtResumo;

    // aba internações
    private JTextArea txtInternacoes;

    // aba prescrições
    private JTable            tabelaPrescricoes;
    private DefaultTableModel modeloPrescricoes;
    private List<Prescricao>  prescricoes;

    // aba exames
    private JTable            tabelaExames;
    private DefaultTableModel modeloExames;
    private List<Exame>       exames;

    // colunas prescrições
    private static final String[] COLS_PRESCRICAO = {
            "ID", "Medicamento", "Dosagem", "Frequência", "Início", "Fim", "Status"
    };

    // colunas exames
    private static final String[] COLS_EXAME = {
            "ID", "Exame", "Solicitação", "Resultado em", "Status"
    };

    // ------------------------------------------------------------------ //
    //  CONSTRUTOR
    // ------------------------------------------------------------------ //
    public TelaProntuario() {
        super("Prontuário Médico");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        construirTopo();
        construirAbas();
        construirRodape();

        carregarIdosas();
    }

    // ------------------------------------------------------------------ //
    //  TOPO — seleção de idosa
    // ------------------------------------------------------------------ //
    private void construirTopo() {
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Selecionar Idosa"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(6, 8, 6, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;

        comboIdosa = new JComboBox<>();
        comboIdosa.setPreferredSize(new Dimension(350, 28));

        JButton btnCarregar = new JButton("📂 Carregar Prontuário");
        btnCarregar.addActionListener(e -> carregarProntuario());

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        topo.add(new JLabel("Idosa:"), gc);

        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1.0;
        topo.add(comboIdosa, gc);

        gc.gridx = 2; gc.gridy = 0; gc.weightx = 0;
        topo.add(btnCarregar, gc);

        add(topo, BorderLayout.NORTH);
    }

    // ------------------------------------------------------------------ //
    //  ABAS
    // ------------------------------------------------------------------ //
    private void construirAbas() {
        abas = new JTabbedPane();

        abas.addTab("📋 Resumo Geral",     construirAbaResumo());
        abas.addTab("💊 Prescrições",       construirAbaPrescricoes());
        abas.addTab("🔬 Exames",            construirAbaExames());
        abas.addTab("🏥 Internações",       construirAbaInternacoes());

        add(abas, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ //
    //  ABA 1 — RESUMO GERAL
    // ------------------------------------------------------------------ //
    private JPanel construirAbaResumo() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtResumo = new JTextArea();
        txtResumo.setEditable(false);
        txtResumo.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtResumo.setText("Selecione uma idosa e clique em 'Carregar Prontuário'.");

        JButton btnAtualizar = new JButton("🔄 Atualizar Resumo");
        btnAtualizar.addActionListener(e -> atualizarResumo());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnAtualizar);

        painel.add(new JScrollPane(txtResumo), BorderLayout.CENTER);
        painel.add(btnPanel, BorderLayout.SOUTH);

        return painel;
    }

    // ------------------------------------------------------------------ //
    //  ABA 2 — PRESCRIÇÕES
    // ------------------------------------------------------------------ //
    private JPanel construirAbaPrescricoes() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modeloPrescricoes = new DefaultTableModel(COLS_PRESCRICAO, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabelaPrescricoes = new JTable(modeloPrescricoes);
        tabelaPrescricoes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);
        tabelaPrescricoes.setRowHeight(24);
        tabelaPrescricoes.getTableHeader().setReorderingAllowed(false);

        tabelaPrescricoes.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabelaPrescricoes.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabelaPrescricoes.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabelaPrescricoes.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabelaPrescricoes.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabelaPrescricoes.getColumnModel().getColumn(5).setPreferredWidth(90);
        tabelaPrescricoes.getColumnModel().getColumn(6).setPreferredWidth(100);

        // painel de botões
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnNovaPrescrição = new JButton("➕ Nova Prescrição");
        JButton btnEncerrar       = new JButton("🔚 Encerrar Prescrição");
        JButton btnExcluirPresc   = new JButton("🗑️ Excluir");

        btnPanel.add(btnNovaPrescrição);
        btnPanel.add(btnEncerrar);
        btnPanel.add(btnExcluirPresc);

        btnNovaPrescrição.addActionListener(e -> novaPrescrição());
        btnEncerrar.addActionListener(e       -> encerrarPrescrição());
        btnExcluirPresc.addActionListener(e   -> excluirPrescrição());

        painel.add(new JScrollPane(tabelaPrescricoes), BorderLayout.CENTER);
        painel.add(btnPanel, BorderLayout.SOUTH);

        return painel;
    }

    // ------------------------------------------------------------------ //
    //  ABA 3 — EXAMES
    // ------------------------------------------------------------------ //
    private JPanel construirAbaExames() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modeloExames = new DefaultTableModel(COLS_EXAME, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabelaExames = new JTable(modeloExames);
        tabelaExames.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaExames.setRowHeight(24);
        tabelaExames.getTableHeader().setReorderingAllowed(false);

        tabelaExames.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabelaExames.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabelaExames.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabelaExames.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabelaExames.getColumnModel().getColumn(4).setPreferredWidth(130);

        // painel de botões
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnNovoExame    = new JButton("➕ Solicitar Exame");
        JButton btnVincular     = new JButton("📎 Vincular Resultado");
        JButton btnVerResultado = new JButton("👁️ Ver Resultado");
        JButton btnExcluirExame = new JButton("🗑️ Excluir");

        btnPanel.add(btnNovoExame);
        btnPanel.add(btnVincular);
        btnPanel.add(btnVerResultado);
        btnPanel.add(btnExcluirExame);

        btnNovoExame.addActionListener(e    -> solicitarExame());
        btnVincular.addActionListener(e     -> vincularResultado());
        btnVerResultado.addActionListener(e -> verResultado());
        btnExcluirExame.addActionListener(e -> excluirExame());

        painel.add(new JScrollPane(tabelaExames), BorderLayout.CENTER);
        painel.add(btnPanel, BorderLayout.SOUTH);

        return painel;
    }

    // ------------------------------------------------------------------ //
    //  ABA 4 — INTERNAÇÕES
    // ------------------------------------------------------------------ //
    private JPanel construirAbaInternacoes() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtInternacoes = new JTextArea();
        txtInternacoes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtInternacoes.setLineWrap(true);
        txtInternacoes.setWrapStyleWord(true);
        txtInternacoes.setText(
                "Carregue o prontuário para editar o histórico de internações.");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnSalvarInternacoes = new JButton("💾 Salvar Internações");
        btnSalvarInternacoes.addActionListener(e -> salvarInternacoes());
        btnPanel.add(btnSalvarInternacoes);

        painel.add(new JScrollPane(txtInternacoes), BorderLayout.CENTER);
        painel.add(btnPanel, BorderLayout.SOUTH);

        return painel;
    }

    // ------------------------------------------------------------------ //
    //  RODAPÉ
    // ------------------------------------------------------------------ //
    private void construirRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());
        rodape.add(btnFechar);
        add(rodape, BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------ //
    //  CARREGAR IDOSAS NO COMBO
    // ------------------------------------------------------------------ //
    private void carregarIdosas() {
        comboIdosa.removeAllItems();
        try {
            List<Idosa> ids = new IdosaDAO().listarTodas();
            for (Idosa i : ids) comboIdosa.addItem(i);

            comboIdosa.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list,
                                                              Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index,
                            isSelected, cellHasFocus);
                    if (value instanceof Idosa i) {
                        setText(i.getId() + " — " + i.getNomeCompleto());
                    }
                    return this;
                }
            });

            if (ids.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nenhuma idosa cadastrada.",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar idosas: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  CARREGAR PRONTUÁRIO COMPLETO
    // ------------------------------------------------------------------ //
    private void carregarProntuario() {
        Idosa idosa = (Idosa) comboIdosa.getSelectedItem();
        if (idosa == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma idosa.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            prontuarioAtual = new ProntuarioDAO().buscarCompleto(idosa.getId());

            if (prontuarioAtual == null) {
                JOptionPane.showMessageDialog(this,
                        "Não foi possível carregar o prontuário.",
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // atualiza todas as abas
            atualizarResumo();
            atualizarTabelaPrescricoes();
            atualizarTabelaExames();
            atualizarInternacoes();

            JOptionPane.showMessageDialog(this,
                    "Prontuário de " + idosa.getNomeCompleto()
                            + " carregado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar prontuário: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  ATUALIZAR ABA RESUMO
    // ------------------------------------------------------------------ //
    private void atualizarResumo() {
        if (prontuarioAtual == null) return;
        txtResumo.setText(prontuarioAtual.gerarResumoHistorico());
        txtResumo.setCaretPosition(0);
    }

    // ------------------------------------------------------------------ //
    //  ATUALIZAR ABA PRESCRIÇÕES
    // ------------------------------------------------------------------ //
    private void atualizarTabelaPrescricoes() {
        modeloPrescricoes.setRowCount(0);
        prescricoes = prontuarioAtual.getPrescricoes();

        for (Prescricao p : prescricoes) {
            String fim    = p.getDataFim() != null
                    ? p.getDataFim().toString() : "Uso contínuo";
            String status = p.isAtivaHoje() ? "✅ Ativa" : "❌ Encerrada";

            modeloPrescricoes.addRow(new Object[]{
                    p.getId(),
                    p.getMedicamento(),
                    p.getDosagem()    != null ? p.getDosagem()    : "",
                    p.getFrequencia() != null ? p.getFrequencia() : "",
                    p.getDataInicio(),
                    fim,
                    status
            });
        }
    }

    // ------------------------------------------------------------------ //
    //  ATUALIZAR ABA EXAMES
    // ------------------------------------------------------------------ //
    private void atualizarTabelaExames() {
        modeloExames.setRowCount(0);
        exames = prontuarioAtual.getExames();

        for (Exame e : exames) {
            String dataResultado = e.getDataResultado() != null
                    ? e.getDataResultado().toString() : "—";

            modeloExames.addRow(new Object[]{
                    e.getId(),
                    e.getDescricao(),
                    e.getDataSolicitacao(),
                    dataResultado,
                    e.getStatus()
            });
        }
    }

    // ------------------------------------------------------------------ //
    //  ATUALIZAR ABA INTERNAÇÕES
    // ------------------------------------------------------------------ //
    private void atualizarInternacoes() {
        String hist = prontuarioAtual.getHistoricoInternacoes();
        txtInternacoes.setText(
                hist != null && !hist.isBlank() ? hist : "");
    }

    // ------------------------------------------------------------------ //
    //  NOVA PRESCRIÇÃO — abre diálogo simples
    // ------------------------------------------------------------------ //
    private void novaPrescrição() {
        if (prontuarioAtual == null) {
            semProntuario(); return;
        }

        JTextField txtMed  = new JTextField(20);
        JTextField txtDos  = new JTextField(15);
        JTextField txtFreq = new JTextField(15);
        JTextField txtIni  = new JTextField(LocalDate.now().toString(), 12);
        JTextField txtFim  = new JTextField("(deixe vazio = uso contínuo)", 20);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Medicamento: *")); p.add(txtMed);
        p.add(new JLabel("Dosagem:"));       p.add(txtDos);
        p.add(new JLabel("Frequência:"));    p.add(txtFreq);
        p.add(new JLabel("Início (yyyy-MM-dd): *")); p.add(txtIni);
        p.add(new JLabel("Fim (yyyy-MM-dd):"));      p.add(txtFim);

        int op = JOptionPane.showConfirmDialog(this, p,
                "Nova Prescrição", JOptionPane.OK_CANCEL_OPTION);
        if (op != JOptionPane.OK_OPTION) return;

        String med = txtMed.getText().trim();
        if (med.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Informe o medicamento.", "Atenção",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate inicio;
        try {
            inicio = LocalDate.parse(txtIni.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data de início inválida.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate fim = null;
        String fimStr = txtFim.getText().trim();
        if (!fimStr.isEmpty() && !fimStr.startsWith("(")) {
            try {
                fim = LocalDate.parse(fimStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Data de fim inválida.", "Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            Prescricao nova = new Prescricao();
            nova.setIdosa(prontuarioAtual.getIdosa());
            nova.setMedicamento(med);
            nova.setDosagem(txtDos.getText().trim().isEmpty()
                    ? null : txtDos.getText().trim());
            nova.setFrequencia(txtFreq.getText().trim().isEmpty()
                    ? null : txtFreq.getText().trim());
            nova.setDataInicio(inicio);
            nova.setDataFim(fim);

            new PrescricaoDAO().inserir(nova);
            prontuarioAtual.getPrescricoes().add(nova);

            atualizarTabelaPrescricoes();
            atualizarResumo();

            JOptionPane.showMessageDialog(this,
                    "Prescrição adicionada com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar prescrição: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  ENCERRAR PRESCRIÇÃO — define data_fim = hoje
    // ------------------------------------------------------------------ //
    private void encerrarPrescrição() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        int linha = tabelaPrescricoes.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma prescrição para encerrar.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Prescricao presc = prescricoes.get(linha);
        if (!presc.isAtivaHoje()) {
            JOptionPane.showMessageDialog(this,
                    "Esta prescrição já está encerrada.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
                "Encerrar prescrição de:\n" + presc.getMedicamento()
                        + "\nData fim = hoje (" + LocalDate.now() + ")?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            presc.setDataFim(LocalDate.now());
            new PrescricaoDAO().atualizar(presc);
            atualizarTabelaPrescricoes();
            atualizarResumo();
            JOptionPane.showMessageDialog(this,
                    "Prescrição encerrada com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao encerrar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  EXCLUIR PRESCRIÇÃO
    // ------------------------------------------------------------------ //
    private void excluirPrescrição() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        int linha = tabelaPrescricoes.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma prescrição para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Prescricao presc = prescricoes.get(linha);
        int conf = JOptionPane.showConfirmDialog(this,
                "Excluir prescrição de:\n" + presc.getMedicamento() + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            new PrescricaoDAO().deletar(presc.getId());
            prontuarioAtual.getPrescricoes().remove(presc);
            atualizarTabelaPrescricoes();
            atualizarResumo();
            JOptionPane.showMessageDialog(this,
                    "Prescrição removida com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao excluir: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  SOLICITAR EXAME
    // ------------------------------------------------------------------ //
    private void solicitarExame() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        JTextField txtDesc = new JTextField(25);
        JTextField txtData = new JTextField(
                LocalDate.now().toString(), 12);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Descrição do exame: *")); p.add(txtDesc);
        p.add(new JLabel("Data solicitação: *"));   p.add(txtData);

        int op = JOptionPane.showConfirmDialog(this, p,
                "Solicitar Exame", JOptionPane.OK_CANCEL_OPTION);
        if (op != JOptionPane.OK_OPTION) return;

        String desc = txtDesc.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Informe a descrição do exame.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dataSolic;
        try {
            dataSolic = LocalDate.parse(txtData.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Exame novo = new Exame();
            novo.setIdosa(prontuarioAtual.getIdosa());
            novo.setDescricao(desc);
            novo.setDataSolicitacao(dataSolic);

            new ExameDAO().inserir(novo);
            prontuarioAtual.getExames().add(novo);

            atualizarTabelaExames();
            atualizarResumo();

            JOptionPane.showMessageDialog(this,
                    "Exame solicitado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao solicitar exame: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  VINCULAR RESULTADO — exigido pelo projeto
    // ------------------------------------------------------------------ //
    private void vincularResultado() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        int linha = tabelaExames.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um exame para vincular o resultado.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Exame exame = exames.get(linha);
        if (exame.temResultado()) {
            int conf = JOptionPane.showConfirmDialog(this,
                    "Este exame já possui resultado.\nDeseja substituir?",
                    "Atenção", JOptionPane.YES_NO_OPTION);
            if (conf != JOptionPane.YES_OPTION) return;
        }

        JTextField txtDataRes  = new JTextField(
                LocalDate.now().toString(), 12);
        JTextArea  txtResultado = new JTextArea(5, 25);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);

        if (exame.getResultado() != null) {
            txtResultado.setText(exame.getResultado());
        }

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0;
        p.add(new JLabel("Data do resultado (yyyy-MM-dd): *"), gc);
        gc.gridx = 1;
        p.add(txtDataRes, gc);

        gc.gridx = 0; gc.gridy = 1;
        gc.anchor = GridBagConstraints.NORTHWEST;
        p.add(new JLabel("Resultado: *"), gc);
        gc.gridx = 1; gc.gridy = 1;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;
        p.add(new JScrollPane(txtResultado), gc);

        int op = JOptionPane.showConfirmDialog(this, p,
                "Vincular Resultado — " + exame.getDescricao(),
                JOptionPane.OK_CANCEL_OPTION);
        if (op != JOptionPane.OK_OPTION) return;

        String resultado = txtResultado.getText().trim();
        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Informe o resultado.", "Atenção",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dataRes;
        try {
            dataRes = LocalDate.parse(txtDataRes.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            new ExameDAO().vincularResultado(
                    exame.getId(), dataRes, resultado);

            // atualiza objeto em memória
            exame.vincularResultado(dataRes, resultado);

            atualizarTabelaExames();
            atualizarResumo();

            JOptionPane.showMessageDialog(this,
                    "Resultado vinculado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao vincular resultado: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  VER RESULTADO COMPLETO
    // ------------------------------------------------------------------ //
    private void verResultado() {
        int linha = tabelaExames.getSelectedRow();
        if (linha == -1 || exames == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um exame.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Exame exame = exames.get(linha);
        if (!exame.temResultado()) {
            JOptionPane.showMessageDialog(this,
                    "Este exame ainda não possui resultado.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(
                "Exame      : " + exame.getDescricao() + "\n" +
                        "Solicitado : " + exame.getDataSolicitacao() + "\n" +
                        "Resultado  : " + exame.getDataResultado() + "\n\n" +
                        exame.getResultado(), 10, 35);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(area),
                "Resultado do Exame",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------ //
    //  EXCLUIR EXAME
    // ------------------------------------------------------------------ //
    private void excluirExame() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        int linha = tabelaExames.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um exame para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Exame exame = exames.get(linha);
        int conf = JOptionPane.showConfirmDialog(this,
                "Excluir exame:\n" + exame.getDescricao() + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            new ExameDAO().deletar(exame.getId());
            prontuarioAtual.getExames().remove(exame);
            atualizarTabelaExames();
            atualizarResumo();
            JOptionPane.showMessageDialog(this,
                    "Exame removido com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao excluir: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ //
    //  SALVAR HISTÓRICO DE INTERNAÇÕES
    // ------------------------------------------------------------------ //
    private void salvarInternacoes() {
        if (prontuarioAtual == null) { semProntuario(); return; }

        String texto = txtInternacoes.getText().trim();
        prontuarioAtual.setHistoricoInternacoes(
                texto.isEmpty() ? null : texto);

        try {
            new ProntuarioDAO().atualizar(prontuarioAtual);
            atualizarResumo();
            JOptionPane.showMessageDialog(this,
                    "Histórico de internações salvo com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    public void preencherIdosa(Idosa idosa) {
        for (int i = 0; i < comboIdosa.getItemCount(); i++) {
            if (comboIdosa.getItemAt(i).getId().equals(idosa.getId())) {
                comboIdosa.setSelectedIndex(i);
                carregarProntuario();
                break;
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  HELPER — aviso sem prontuário carregado
    // ------------------------------------------------------------------ //
    private void semProntuario() {
        JOptionPane.showMessageDialog(this,
                "Carregue o prontuário de uma idosa primeiro.",
                "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}