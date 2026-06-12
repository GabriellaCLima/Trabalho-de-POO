package ui.telas;

import service.RelatorioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

public class TelaMenu extends JFrame {

    // ------------------------------------------------------------------ //
    //  CONSTRUTOR
    // ------------------------------------------------------------------ //
    public TelaMenu() {
        super("Recanto do Sagrado Coração — Sistema de Gestão");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        setResizable(false);

        construirCabecalho();
        construirMenu();
        construirRodape();
    }

    // ------------------------------------------------------------------ //
    //  CABEÇALHO
    // ------------------------------------------------------------------ //
    private void construirCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(new Color(63, 81, 181));
        cabecalho.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel titulo = new JLabel(
                "🏠 Recanto do Sagrado Coração",
                SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(
                "Sistema de Gestão de Idosas — POO 2026.1",
                SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(220, 220, 255));

        cabecalho.add(titulo,    BorderLayout.CENTER);
        cabecalho.add(subtitulo, BorderLayout.SOUTH);

        add(cabecalho, BorderLayout.NORTH);
    }

    // ------------------------------------------------------------------ //
    //  MENU PRINCIPAL — grade de botões
    // ------------------------------------------------------------------ //
    private void construirMenu() {
        JPanel grade = new JPanel(new GridLayout(3, 3, 16, 16));
        grade.setBorder(new EmptyBorder(24, 32, 16, 32));
        grade.setBackground(new Color(245, 245, 250));

        // ---- botões ----
        JButton btnIdosas       = criarBotao(
                "👵", "Cadastro de Idosas",
                new Color(63, 81, 181));

        JButton btnEventos      = criarBotao(
                "⚠️", "Eventos Sentinelas",
                new Color(211, 47, 47));

        JButton btnVacinas      = criarBotao(
                "💉", "Controle de Vacinas",
                new Color(46, 125, 50));

        JButton btnConsultas    = criarBotao(
                "🩺", "Consultas Médicas",
                new Color(0, 131, 143));

        JButton btnProntuario   = criarBotao(
                "📋", "Prontuário Médico",
                new Color(123, 31, 162));

        JButton btnRelatorio    = criarBotao(
                "📊", "Relatórios por Período",
                new Color(230, 81, 0));

        JButton btnIndicadores  = criarBotao(
                "📈", "Indicadores ANVISA",
                new Color(21, 101, 192));

        JButton btnProfissionais = criarBotao(
                "👨‍⚕️", "Profissionais de Saúde",
                new Color(0, 105, 92));

        JButton btnSair         = criarBotao(
                "🚪", "Sair",
                new Color(97, 97, 97));

        grade.add(btnIdosas);
        grade.add(btnEventos);
        grade.add(btnVacinas);
        grade.add(btnConsultas);
        grade.add(btnProntuario);
        grade.add(btnRelatorio);
        grade.add(btnIndicadores);
        grade.add(btnProfissionais);
        grade.add(btnSair);

        add(grade, BorderLayout.CENTER);

        // ---- ações ----
        btnIdosas.addActionListener(e ->
                new TelaIdosas().setVisible(true));

        btnEventos.addActionListener(e ->
                new TelaEventoSentinela().setVisible(true));

        btnVacinas.addActionListener(e ->
                new TelaVacinas().setVisible(true));

        btnConsultas.addActionListener(e ->
                new TelaConsulta().setVisible(true));

        btnProntuario.addActionListener(e ->
                new TelaProntuario().setVisible(true));

        btnRelatorio.addActionListener(e ->
                new TelaRelatorioPeriodo().setVisible(true));

        btnIndicadores.addActionListener(e ->
                abrirIndicadoresANVISA());

        btnProfissionais.addActionListener(e ->
                new TelaProfissionalSaude().setVisible(true));

        btnSair.addActionListener(e -> confirmarSaida());
    }

    // ------------------------------------------------------------------ //
    //  RODAPÉ
    // ------------------------------------------------------------------ //
    private void construirRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(new Color(224, 224, 224));
        rodape.setBorder(new EmptyBorder(6, 16, 6, 16));

        JLabel info = new JLabel(
                "Unichristus — Programação Orientada a Objetos 2026.1  |  " +
                        "CNPJ: 07.370.422/0001-06  |  Fone: (85) 3281-4139",
                SwingConstants.CENTER);
        info.setFont(new Font("SansSerif", Font.PLAIN, 11));
        info.setForeground(Color.DARK_GRAY);

        rodape.add(info, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------ //
    //  HELPER — cria botão padronizado do menu
    // ------------------------------------------------------------------ //
    private JButton criarBotao(String icone, String texto, Color cor) {
        JButton btn = new JButton(
                "<html><center>" + icone +
                        "<br><b>" + texto + "</b></center></html>");

        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        // efeito hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            final Color original = cor;
            final Color hover    = cor.brighter();

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(original);
            }
        });

        return btn;
    }

    // ------------------------------------------------------------------ //
    //  INDICADORES ANVISA — diálogo de seleção mês/ano
    // ------------------------------------------------------------------ //
    private void abrirIndicadoresANVISA() {
        // meses
        String[] meses = {
                "Janeiro", "Fevereiro", "Março", "Abril",
                "Maio", "Junho", "Julho", "Agosto",
                "Setembro", "Outubro", "Novembro", "Dezembro"
        };

        JComboBox<String> comboMes = new JComboBox<>(meses);
        comboMes.setSelectedIndex(
                java.time.LocalDate.now().getMonthValue() - 1);

        JSpinner spinnerAno = new JSpinner(
                new SpinnerNumberModel(
                        java.time.LocalDate.now().getYear(),
                        2000, 2100, 1));
        spinnerAno.setEditor(
                new JSpinner.NumberEditor(spinnerAno, "#"));

        JPanel painel = new JPanel(new GridLayout(2, 2, 8, 8));
        painel.add(new JLabel("Mês:"));
        painel.add(comboMes);
        painel.add(new JLabel("Ano:"));
        painel.add(spinnerAno);

        int op = JOptionPane.showConfirmDialog(this, painel,
                "Indicadores ANVISA — Selecione o período",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (op != JOptionPane.OK_OPTION) return;

        int mes = comboMes.getSelectedIndex() + 1;
        int ano = (int) spinnerAno.getValue();

        try {
            String relatorio =
                    new RelatorioService()
                            .gerarRelatorioMensalANVISA(mes, ano);

            JTextArea area = new JTextArea(relatorio, 20, 50);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));

            JOptionPane.showMessageDialog(this,
                    new JScrollPane(area),
                    "Indicadores ANVISA — " + meses[mes - 1] + "/" + ano,
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar indicadores: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void confirmarSaida() {
        int op = JOptionPane.showConfirmDialog(this,
                "Deseja realmente sair do sistema?",
                "Confirmar Saída",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (op == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}