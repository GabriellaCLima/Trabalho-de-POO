package ui.telas;

import dao.EventoSentinelaDAO;
import dao.IdosaDAO;
import model.EventoSentinela;
import model.EventoSentinelaTipo;
import model.Idosa;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TelaEventoSentinela extends JFrame {

    private JComboBox<Idosa> comboIdosa;
    private JComboBox<EventoSentinelaTipo> comboTipo;
    private JTextField txtData; // formato yyyy-MM-dd

    public TelaEventoSentinela() {
        super("Registrar Evento Sentinela");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        comboIdosa = new JComboBox<>();
        comboTipo = new JComboBox<>(EventoSentinelaTipo.values());
        txtData = new JTextField(LocalDate.now().toString(), 12);

        int row = 0;

        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Idosa:"), gc);
        gc.gridx = 1; gc.gridy = row++;
        form.add(comboIdosa, gc);

        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Evento:"), gc);
        gc.gridx = 1; gc.gridy = row++;
        form.add(comboTipo, gc);

        gc.gridx = 0; gc.gridy = row;
        form.add(new JLabel("Data (yyyy-MM-dd):"), gc);
        gc.gridx = 1; gc.gridy = row++;
        form.add(txtData, gc);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnFechar = new JButton("Fechar");

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnSalvar);
        botoes.add(btnFechar);

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        btnFechar.addActionListener(e -> dispose());

        btnSalvar.addActionListener(e -> {
            try {
                Idosa idosa = (Idosa) comboIdosa.getSelectedItem();
                EventoSentinelaTipo tipo = (EventoSentinelaTipo) comboTipo.getSelectedItem();
                LocalDate data = LocalDate.parse(txtData.getText().trim());

                if (idosa == null) {
                    JOptionPane.showMessageDialog(this, "Selecione uma idosa.");
                    return;
                }

                EventoSentinela ev = new EventoSentinela();
                ev.setIdosa(idosa);
                ev.setTipo(tipo);
                ev.setDataEvento(data);

                new EventoSentinelaDAO().inserir(ev);

                JOptionPane.showMessageDialog(this, "Evento salvo com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
            }
        });

        carregarIdosas();
    }

    private void carregarIdosas() {
        comboIdosa.removeAllItems();
        try {
            List<Idosa> ids = new IdosaDAO().listarTodas();
            for (Idosa i : ids) {
                comboIdosa.addItem(i);
            }
            // render custom simples
            comboIdosa.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Idosa) {
                        Idosa id = (Idosa) value;
                        setText(id.getId() + " - " + id.getNomeCompleto());
                    }
                    return this;
                }
            });

            if (ids.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nenhuma idosa encontrada na tabela idosa. " +
                                "Por enquanto, insira manualmente no banco ou implemente o CRUD de idosas na próxima parte.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar idosas: " + e.getMessage());
        }
    }
}
