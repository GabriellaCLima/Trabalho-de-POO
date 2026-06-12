package ui.telas;

import dao.IdosaDAO;
import model.Idosa;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TelaFormIdosa extends JDialog {

    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtNascimento;
    private JTextField txtNomeMae;
    private JTextField txtCartaoSus;
    private JTextField txtDataEntrada;

    private final TelaIdosas telaPai;

    // se vier preenchida = modo edição | null = modo inserção
    private final Idosa idosaEdicao;


    public TelaFormIdosa(TelaIdosas pai, Idosa idosa) {
        super(pai, idosa == null ? "Nova Idosa" : "Editar Idosa", true);
        this.telaPai      = pai;
        this.idosaEdicao  = idosa;

        setSize(500, 380);
        setLocationRelativeTo(pai);
        setResizable(false);
        setLayout(new BorderLayout(8, 8));

        construirFormulario();
        construirBotoes();

        // se for edição, preenche os campos com os dados existentes
        if (idosaEdicao != null) {
            preencherCampos(idosaEdicao);
        }
    }

    //  FORMULÁRIO

    private void construirFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(6, 6, 6, 6);
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        txtNome        = new JTextField(30);
        txtCpf         = new JTextField(15);
        txtNascimento  = new JTextField(12);
        txtNomeMae     = new JTextField(30);
        txtCartaoSus   = new JTextField(20);
        txtDataEntrada = new JTextField(12);

        // dicas de formato nas datas
        txtNascimento.setToolTipText("Formato: yyyy-MM-dd  (ex: 1945-03-22)");
        txtDataEntrada.setToolTipText("Formato: yyyy-MM-dd  (ex: 2020-01-15)");

        // linha 0 — Nome completo
        adicionarLinha(form, gc, 0, "Nome Completo: *", txtNome);

        // linha 1 — CPF
        adicionarLinha(form, gc, 1, "CPF: *", txtCpf);

        // linha 2 — Data de nascimento
        adicionarLinha(form, gc, 2, "Data de Nascimento: *\n(yyyy-MM-dd)", txtNascimento);

        // linha 3 — Nome da mãe
        adicionarLinha(form, gc, 3, "Nome da Mãe:", txtNomeMae);

        // linha 4 — Cartão SUS
        adicionarLinha(form, gc, 4, "Cartão SUS:", txtCartaoSus);

        // linha 5 — Data de entrada
        adicionarLinha(form, gc, 5, "Data de Entrada: *\n(yyyy-MM-dd)", txtDataEntrada);

        // nota de campos obrigatórios
        gc.gridx = 0; gc.gridy = 6;
        gc.gridwidth = 2;
        JLabel nota = new JLabel("  * Campos obrigatórios");
        nota.setForeground(Color.GRAY);
        nota.setFont(new Font("SansSerif", Font.ITALIC, 11));
        form.add(nota, gc);

        add(form, BorderLayout.CENTER);
    }

    // helper — adiciona par (label + campo) em uma linha do GridBag
    private void adicionarLinha(JPanel form, GridBagConstraints gc,
                                int linha, String labelTxt, JTextField campo) {
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = linha;
        gc.weightx = 0;
        form.add(new JLabel(labelTxt), gc);

        gc.gridx = 1; gc.gridy = linha;
        gc.weightx = 1.0;
        form.add(campo, gc);
    }

    // ------------------------------------------------------------------ //
    //  BOTÕES
    // ------------------------------------------------------------------ //
    private void construirBotoes() {
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));

        JButton btnSalvar   = new JButton("💾 Salvar");
        JButton btnCancelar = new JButton("Cancelar");

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvar());
    }

    // ------------------------------------------------------------------ //
    //  PREENCHER CAMPOS (modo edição)
    // ------------------------------------------------------------------ //
    private void preencherCampos(Idosa i) {
        txtNome.setText(i.getNomeCompleto());
        txtCpf.setText(i.getCpf());
        txtNascimento.setText(i.getDataNascimento().toString());
        txtNomeMae.setText(i.getNomeMae()    != null ? i.getNomeMae()    : "");
        txtCartaoSus.setText(i.getCartaoSus() != null ? i.getCartaoSus() : "");
        txtDataEntrada.setText(i.getDataEntrada().toString());
    }

    // ------------------------------------------------------------------ //
    //  SALVAR — validação + persistência
    // ------------------------------------------------------------------ //
    private void salvar() {

        // --- validação dos campos obrigatórios ---
        String nome        = txtNome.getText().trim();
        String cpf         = txtCpf.getText().trim();
        String nascimento  = txtNascimento.getText().trim();
        String nomeMae     = txtNomeMae.getText().trim();
        String cartaoSus   = txtCartaoSus.getText().trim();
        String dataEntrada = txtDataEntrada.getText().trim();

        if (nome.isEmpty() || cpf.isEmpty() || nascimento.isEmpty() || dataEntrada.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha todos os campos obrigatórios (*)",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // --- parse das datas ---
        LocalDate dtNascimento;
        LocalDate dtEntrada;

        try {
            dtNascimento = LocalDate.parse(nascimento);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data de Nascimento inválida.\nUse o formato yyyy-MM-dd  (ex: 1945-03-22)",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
            txtNascimento.requestFocus();
            return;
        }

        try {
            dtEntrada = LocalDate.parse(dataEntrada);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Data de Entrada inválida.\nUse o formato yyyy-MM-dd  (ex: 2020-01-15)",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
            txtDataEntrada.requestFocus();
            return;
        }

        // --- monta o objeto ---
        Idosa idosa = (idosaEdicao != null) ? idosaEdicao : new Idosa();
        idosa.setNomeCompleto(nome);
        idosa.setCpf(cpf);
        idosa.setDataNascimento(dtNascimento);
        idosa.setNomeMae(nomeMae.isEmpty()   ? null : nomeMae);
        idosa.setCartaoSus(cartaoSus.isEmpty() ? null : cartaoSus);
        idosa.setDataEntrada(dtEntrada);

        // --- persiste ---
        try {
            IdosaDAO dao = new IdosaDAO();
            if (idosaEdicao == null) {
                dao.inserir(idosa);
                JOptionPane.showMessageDialog(this,
                        "Idosa cadastrada com sucesso!\nID gerado: " + idosa.getId(),
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.atualizar(idosa);
                JOptionPane.showMessageDialog(this,
                        "Dados atualizados com sucesso!",
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            telaPai.carregarTabela(); // atualiza a tabela na tela pai
            dispose();               // fecha o formulário

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao salvar: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}