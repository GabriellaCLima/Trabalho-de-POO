package ui.telas;

import dao.ConsultaDAO;
import dao.IdosaDAO;
import dao.ProfissionalSaudeDAO;
import model.Consulta;
import model.Idosa;
import model.ProfissionalSaude;
import model.TipoConsulta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TelaConsulta extends JFrame {

    private JComboBox<Idosa> comboIdosa;
    private JTable  tabela;
    private DefaultTableModel  modeloTabela;
    private List<Consulta>  consultas;

    // campos do formulário
    private JComboBox<ProfissionalSaude> comboProfissional;
    private JComboBox<TipoConsulta> comboTipo;
    private JTextField txtDataHora;
    private JTextField  txtMotivo;
    private JTextField txtCid;
    private JTextArea txtAnotacoes;

    // filtros de busca
    private JTextField txtFiltroInicio;
    private JTextField txtFiltroFim;
    private JComboBox<ProfissionalSaude> comboFiltroProfissional;

    // consulta em edição
    private Consulta consultaEmEdicao = null;

    // colunas
    private static final String[] COLUNAS = {
            "ID", "Data/Hora", "Tipo", "Profissional", "Motivo", "CID-10"
    };

    public TelaConsulta() {
        super("Consultas Médicas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        construirTopo();
        construirCentro();
        construirRodape();

        carregarIdosas();
        carregarProfissionais();
    }


    //  TOPO — seleção de idosa + filtros de busca

    private void construirTopo() {
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Filtros de Busca"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(4, 8, 4, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;

        comboIdosa              = new JComboBox<>();
        txtFiltroInicio         = new JTextField(LocalDate.now()
                .minusMonths(1).toString(), 11);
        txtFiltroFim            = new JTextField(LocalDate.now().toString(), 11);
        comboFiltroProfissional = new JComboBox<>();

        txtFiltroInicio.setToolTipText("Formato: yyyy-MM-dd");
        txtFiltroFim.setToolTipText("Formato: yyyy-MM-dd");

        JButton btnBuscar = new JButton("🔍 Buscar");
        JButton btnTodas  = new JButton("📋 Todas");

        btnBuscar.addActionListener(e -> buscarComFiltro());
        btnTodas.addActionListener(e  -> carregarTabela());

        // linha 0
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        topo.add(new JLabel("Idosa: *"), gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1.0;
        topo.add(comboIdosa, gc);

        gc.gridx = 2; gc.gridy = 0; gc.weightx = 0;
        topo.add(new JLabel("Início:"), gc);
        gc.gridx = 3; gc.gridy = 0; gc.weightx = 0.5;
        topo.add(txtFiltroInicio, gc);

        gc.gridx = 4; gc.gridy = 0; gc.weightx = 0;
        topo.add(new JLabel("Fim:"), gc);
        gc.gridx = 5; gc.gridy = 0; gc.weightx = 0.5;
        topo.add(txtFiltroFim, gc);

        // linha 1
        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        topo.add(new JLabel("Profissional:"), gc);
        gc.gridx = 1; gc.gridy = 1; gc.weightx = 1.0;
        topo.add(comboFiltroProfissional, gc);

        gc.gridx = 2; gc.gridy = 1; gc.weightx = 0;
        topo.add(btnBuscar, gc);
        gc.gridx = 3; gc.gridy = 1;
        topo.add(btnTodas, gc);

        add(topo, BorderLayout.NORTH);
    }

    private void construirCentro() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(520);
        split.setResizeWeight(0.55);

        // lado esquerdo: tabela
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
        tabela.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(70);

        // ao selecionar linha preenche formulário
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormulario();
        });

        split.setLeftComponent(new JScrollPane(tabela));

        //lado direito: formulário
        split.setRightComponent(construirFormulario());
        add(split, BorderLayout.CENTER);
    }


    //  FORMULÁRIO

    private JPanel construirFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da Consulta"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 8, 5, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        comboProfissional = new JComboBox<>();
        comboTipo = new JComboBox<>(TipoConsulta.values());
        txtDataHora  = new JTextField(
                LocalDate.now() + "T08:00", 16);
        txtMotivo  = new JTextField(20);
        txtCid  = new JTextField(10);
        txtAnotacoes = new JTextArea(4, 20);
        txtAnotacoes.setLineWrap(true);
        txtAnotacoes.setWrapStyleWord(true);

        txtDataHora.setToolTipText(
                "Formato: yyyy-MM-ddTHH:mm  (ex: 2024-03-15T09:30)");

        int row = 0;

        adicionarLinha(form, gc, row++, "Profissional: *", comboProfissional);
        adicionarLinha(form, gc, row++, "Tipo: *", comboTipo);
        adicionarLinha(form, gc, row++, "Data/Hora: *\n(yyyy-MM-ddTHH:mm)", txtDataHora);
        adicionarLinha(form, gc, row++, "Motivo:", txtMotivo);
        adicionarLinha(form, gc, row++, "CID-10:", txtCid);

        // anotações — textarea com scroll
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        gc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Anotações:"), gc);
        gc.gridx = 1; gc.gridy = row++; gc.weightx = 1.0;
        gc.weighty = 1.0; gc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(txtAnotacoes), gc);
        gc.weighty = 0; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor  = GridBagConstraints.CENTER;

        // botões
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        JButton btnNovo       = new JButton("➕ Novo");
        JButton btnSalvar     = new JButton("💾 Salvar");
        JButton btnExcluir    = new JButton("🗑️ Excluir");
        JButton btnEncaminhar = new JButton("📄 Encaminhamento");

        btnPanel.add(btnNovo);
        btnPanel.add(btnSalvar);
        btnPanel.add(btnExcluir);
        btnPanel.add(btnEncaminhar);

        gc.gridx = 0; gc.gridy = row;
        gc.gridwidth = 2;
        form.add(btnPanel, gc);

        // nota
        gc.gridy = row + 1;
        JLabel nota = new JLabel("  * Campos obrigatórios");
        nota.setForeground(Color.GRAY);
        nota.setFont(new Font("SansSerif", Font.ITALIC, 11));
        form.add(nota, gc);

        // ações
        btnNovo.addActionListener(e       -> limparFormulario());
        btnSalvar.addActionListener(e     -> salvar());
        btnExcluir.addActionListener(e    -> excluir());
        btnEncaminhar.addActionListener(e -> gerarEncaminhamento());

        return form;
    }

    // adiciona linha label + componente
    private void adicionarLinha(JPanel form, GridBagConstraints gc,
                                int linha, String labelTxt,
                                JComponent campo) {
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = linha; gc.weightx = 0;
        gc.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(labelTxt), gc);
        gc.gridx = 1; gc.gridy = linha; gc.weightx = 1.0;
        form.add(campo, gc);
    }


    //  RODAPÉ

    private void construirRodape() {
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());
        rodape.add(btnFechar);
        add(rodape, BorderLayout.SOUTH);
    }


    //  CARREGAR IDOSAS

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

            // ao trocar idosa recarrega tabela
            comboIdosa.addActionListener(e -> carregarTabela());

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar idosas: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    //  CARREGAR PROFISSIONAIS — formulário e filtro

    private void carregarProfissionais() {
        try {
            List<ProfissionalSaude> profs =
                    new ProfissionalSaudeDAO().listarTodos();

            comboProfissional.removeAllItems();
            comboFiltroProfissional.removeAllItems();

            // opção "Todos" no filtro
            comboFiltroProfissional.addItem(null);

            for (ProfissionalSaude p : profs) {
                comboProfissional.addItem(p);
                comboFiltroProfissional.addItem(p);
            }

            // renderer para ambos os combos
            DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list,
                                                              Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index,
                            isSelected, cellHasFocus);
                    if (value instanceof ProfissionalSaude p) {
                        setText(p.getNome()
                                + (p.getEspecialidade() != null
                                ? " (" + p.getEspecialidade() + ")" : ""));
                    } else {
                        setText("— Todos —");
                    }
                    return this;
                }
            };

            comboProfissional.setRenderer(renderer);
            comboFiltroProfissional.setRenderer(renderer);

            if (profs.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nenhum profissional cadastrado.\n" +
                                "Cadastre profissionais antes de registrar consultas.",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar profissionais: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    //  CARREGAR TABELA — todas as consultas da idosa

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        consultas = null;
        limparFormulario();

        Idosa idosa = (Idosa) comboIdosa.getSelectedItem();
        if (idosa == null) return;

        try {
            consultas = new ConsultaDAO().listarPorIdosa(idosa.getId());
            preencherTabela(consultas);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar consultas: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    //  BUSCAR COM FILTRO — por data ou profissional

    private void buscarComFiltro() {
        Idosa idosa = (Idosa) comboIdosa.getSelectedItem();
        if (idosa == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma idosa.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String inicioStr = txtFiltroInicio.getText().trim();
        String fimStr = txtFiltroFim.getText().trim();

        LocalDate inicio;
        LocalDate fim;

        try {
            inicio = LocalDate.parse(inicioStr);
            fim = LocalDate.parse(fimStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Datas de filtro inválidas.\nUse o formato yyyy-MM-dd.",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            ConsultaDAO dao = new ConsultaDAO();
            ProfissionalSaude profFiltro =
                    (ProfissionalSaude) comboFiltroProfissional.getSelectedItem();

            if (profFiltro != null) {
                // filtra por data E profissional
                consultas = dao.buscarPorProfissional(
                        idosa.getId(), profFiltro.getId());
                // aplica filtro de data na lista retornada
                consultas = consultas.stream()
                        .filter(c -> {
                            LocalDate d = c.getDataHora().toLocalDate();
                            return !d.isBefore(inicio) && !d.isAfter(fim);
                        })
                        .toList();
            } else {
                // filtra apenas por data
                consultas = dao.buscarPorData(idosa.getId(), inicio, fim);
            }

            modeloTabela.setRowCount(0);
            preencherTabela(consultas);

            if (consultas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nenhuma consulta encontrada para os filtros informados.",
                        "Resultado", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro na busca: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    //  PREENCHER TABELA
    private void preencherTabela(List<Consulta> lista) {
        modeloTabela.setRowCount(0);
        for (Consulta c : lista) {
            modeloTabela.addRow(new Object[]{
                    c.getId(),
                    c.getDataHora(),
                    c.getTipo().getLabel(),
                    c.getProfissional().getNome(),
                    c.getMotivo(),
                    c.getDiagnosticoCid()
            });
        }
    }


    //  PREENCHER FORMULÁRIO
    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha == -1 || consultas == null) {
            consultaEmEdicao = null;
            return;
        }

        consultaEmEdicao = consultas.get(linha);

        // profissional
        for (int i = 0; i < comboProfissional.getItemCount(); i++) {
            ProfissionalSaude p = comboProfissional.getItemAt(i);
            if (p != null && p.getId()
                    .equals(consultaEmEdicao.getProfissional().getId())) {
                comboProfissional.setSelectedIndex(i);
                break;
            }
        }

        comboTipo.setSelectedItem(consultaEmEdicao.getTipo());
        txtDataHora.setText(consultaEmEdicao.getDataHora().toString()
                .replace("T", "T").substring(0, 16));
        txtMotivo.setText(consultaEmEdicao.getMotivo() != null
                ? consultaEmEdicao.getMotivo() : "");
        txtCid.setText(consultaEmEdicao.getDiagnosticoCid() != null
                ? consultaEmEdicao.getDiagnosticoCid() : "");
        txtAnotacoes.setText(consultaEmEdicao.getAnotacoes() != null
                ? consultaEmEdicao.getAnotacoes() : "");
    }


    //  LIMPAR FORMULÁRIO

    private void limparFormulario() {
        consultaEmEdicao = null;
        if (comboProfissional.getItemCount() > 0)
            comboProfissional.setSelectedIndex(0);
        comboTipo.setSelectedIndex(0);
        txtDataHora.setText(LocalDate.now() + "T08:00");
        txtMotivo.setText("");
        txtCid.setText("");
        txtAnotacoes.setText("");
        tabela.clearSelection();
    }


    //  SALVAR

    private void salvar() {
        Idosa idosa = (Idosa) comboIdosa.getSelectedItem();
        if (idosa == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma idosa.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ProfissionalSaude prof =
                (ProfissionalSaude) comboProfissional.getSelectedItem();
        if (prof == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um profissional.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dataStr = txtDataHora.getText().trim();
        if (dataStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Informe a data e hora da consulta.",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDateTime dataHora;
        try {
            dataHora = LocalDateTime.parse(dataStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data/Hora inválida.\n" +
                            "Use o formato yyyy-MM-ddTHH:mm  (ex: 2024-03-15T09:30)",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
            txtDataHora.requestFocus();
            return;
        }

        try {
            ConsultaDAO dao = new ConsultaDAO();

            Consulta con = (consultaEmEdicao != null)
                    ? consultaEmEdicao : new Consulta();

            con.setIdosa(idosa);
            con.setProfissional(prof);
            con.setDataHora(dataHora);
            con.setTipo((TipoConsulta) comboTipo.getSelectedItem());
            con.setMotivo(txtMotivo.getText().trim().isEmpty()
                    ? null : txtMotivo.getText().trim());
            con.setDiagnosticoCid(txtCid.getText().trim().isEmpty()
                    ? null : txtCid.getText().trim());
            con.setAnotacoes(txtAnotacoes.getText().trim().isEmpty()
                    ? null : txtAnotacoes.getText().trim());

            if (consultaEmEdicao == null) {
                dao.inserir(con);
                JOptionPane.showMessageDialog(this,
                        "Consulta registrada com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.atualizar(con);
                JOptionPane.showMessageDialog(this,
                        "Consulta atualizada com sucesso!",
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


    //  EXCLUIR
    private void excluir() {
        if (consultaEmEdicao == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma consulta na tabela para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Excluir a consulta de:\n"
                        + consultaEmEdicao.getDataHora().toLocalDate()
                        + " — " + consultaEmEdicao.getTipo().getLabel() + "?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacao != JOptionPane.YES_OPTION) return;

        try {
            new ConsultaDAO().deletar(consultaEmEdicao.getId());
            JOptionPane.showMessageDialog(this,
                    "Consulta removida com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarTabela();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao excluir: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    //  GERAR ENCAMINHAMENTO
    private void gerarEncaminhamento() {
        if (consultaEmEdicao == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma consulta para gerar o encaminhamento.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String destino = JOptionPane.showInputDialog(this,
                "Informe o destino do encaminhamento\n" +
                        "(ex: Cardiologia, Raio-X, Laboratório):",
                "Gerar Encaminhamento",
                JOptionPane.QUESTION_MESSAGE);

        if (destino == null || destino.isBlank()) return;

        String texto = consultaEmEdicao.gerarEncaminhamento(destino);

        // exibe em área de texto rolável
        JTextArea area = new JTextArea(texto, 14, 40);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(this,
                new JScrollPane(area),
                "Encaminhamento",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void preencherIdosa(Idosa idosa) {
        for (int i = 0; i < comboIdosa.getItemCount(); i++) {
            if (comboIdosa.getItemAt(i).getId().equals(idosa.getId())) {
                comboIdosa.setSelectedIndex(i);
                break;
            }
        }
    }
}