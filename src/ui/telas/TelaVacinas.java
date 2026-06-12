package ui.telas;

import dao.IdosaDAO;
import dao.VacinaDAO;
import model.Idosa;
import model.Vacina;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TelaVacinas extends JFrame {
    
    private JComboBox<Idosa>  comboIdosa;
    private JTable            tabela;
    private DefaultTableModel modeloTabela;
    private List<Vacina>      vacinas;

    // campos do formulário
    private JTextField txtIdentificacao;
    private JTextField txtDataAplicacao;

    // vacina selecionada para edição
    private Vacina vacinaEmEdicao = null;

    // colunas
    private static final String[] COLUNAS = {
            "ID", "Vacina", "Data de Aplicação"
    };

    public TelaVacinas() {
        super("Controle de Vacinas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        construirTopo();
        construirCentro();
        construirRodape();

        carregarIdosas();
    }


    //  TOPO — seleção de idosa + percentual de vacinação

    private void construirTopo() {
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Selecionar Idosa"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(6, 8, 6, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;

        comboIdosa = new JComboBox<>();
        comboIdosa.setPreferredSize(new Dimension(300, 28));

        // ao trocar a idosa, recarrega a tabela
        comboIdosa.addActionListener(e -> carregarTabela());

        JButton btnPercentual = new JButton("📊 % Vacinação por tipo");
        btnPercentual.addActionListener(e -> calcularPercentual());

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        topo.add(new JLabel("Idosa:"), gc);

        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1.0;
        topo.add(comboIdosa, gc);

        gc.gridx = 2; gc.gridy = 0; gc.weightx = 0;
        topo.add(btnPercentual, gc);

        add(topo, BorderLayout.NORTH);
    }


    private void construirCentro() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(420);
        split.setResizeWeight(0.55);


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
        tabela.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(120);

        // ao selecionar linha, preenche o formulário
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) preencherFormulario();
        });

        split.setLeftComponent(new JScrollPane(tabela));


        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da Vacina"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(8, 8, 8, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        txtIdentificacao = new JTextField(20);
        txtDataAplicacao = new JTextField(LocalDate.now().toString(), 12);
        txtDataAplicacao.setToolTipText("Formato: yyyy-MM-dd");

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(new JLabel("Vacina: *"), gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1.0;
        form.add(txtIdentificacao, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(new JLabel("Data (yyyy-MM-dd): *"), gc);
        gc.gridx = 1; gc.gridy = 1; gc.weightx = 1.0;
        form.add(txtDataAplicacao, gc);

        // botões do formulário
        JPanel btn