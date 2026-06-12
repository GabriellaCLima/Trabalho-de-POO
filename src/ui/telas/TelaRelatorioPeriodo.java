package ui.telas;

import dao.EventoSentinelaDAO;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class TelaRelatorioPeriodo extends JFrame {

    private JTextField txtInicio;
    private JTextField txtFim;
    private JLabel lblResultado;

    public TelaRelatorioPeriodo() {
        super("Relatório por Período - Incidentes (B)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtInicio = new JTextField(LocalDate.now().minusMonths(1).toString(), 12);
        txtFim = new JTextField(LocalDate.now().toString(), 12);

        int row = 0;
        gc.gridx = 0; gc.gridy = row;
        top.add(new JLabel("Data início (yyyy-MM-dd):"), gc);
        gc.gridx = 1; gc.gridy = row++;
        top.add(txtInicio, gc);

        gc.gridx = 0; gc.gridy = row;
        top.add(new JLabel("Data fim (yyyy-MM-dd):"), gc);
        gc.gridx = 1; gc.gridy = row++;
        top.add(txtFim, gc);

        JButton btnCalcular = new JButton("Calcular percentual");
        btnCalcular.addActionListener(e -> calcular());

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblResultado = new JLabel("Percentual: -");
        center.add(lblResultado);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dispose());
        bottom.add(btnFechar);

        JPanel south = new JPanel(new BorderLayout());
        south.add(btnCalcular, BorderLayout.WEST);
        south.add(bottom, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
    }

    private void calcular() {
        try {
            LocalDate inicio = LocalDate.parse(txtInicio.getText().trim());
            LocalDate fim = LocalDate.parse(txtFim.getText().trim());

            double p = new EventoSentinelaDAO().percentualIdosasComIncidenteGeral(inicio, fim);
            lblResultado.setText(String.format("Percentual de idosas com ≥ 1 incidente: %.2f%%", p));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro no cálculo: " + ex.getMessage());
        }
    }
}