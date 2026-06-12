package ui.telas;

import ui.telas.TelaEventoSentinela;
import ui.telas.TelaRelatorioPeriodo;

import javax.swing.*;
import java.awt.*;

public class TelaIdosas extends JFrame {

    public TelaIdosas() {
        super("Cadastro de Idosas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        DefaultListModel<String> model = new DefaultListModel<>();
        model.addElement("Cadastre algumas idosas no banco (tabela idosa) ou implemente o CRUD depois.");
        model.addElement("Depois use 'Registrar Evento Sentinela'.");

        JList<String> lista = new JList<>(model);
        add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEvento = new JButton("Registrar Evento Sentinela");
        JButton btnRelatorio = new JButton("Relatório por Período");

        painelBotoes.add(btnEvento);
        painelBotoes.add(btnRelatorio);
        add(painelBotoes, BorderLayout.SOUTH);

        btnEvento.addActionListener(e -> new TelaEventoSentinela().setVisible(true));
        btnRelatorio.addActionListener(e -> new TelaRelatorioPeriodo().setVisible(true));
    }
}