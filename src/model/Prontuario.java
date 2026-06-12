package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Prontuario {

    private Integer id;
    private Idosa idosa;
    private String  historicoInternacoes; // texto livre

    // listas carregadas sob demanda pelos DAOs
    private List<Consulta> consultas = new ArrayList<>();
    private List<Prescricao> prescricoes = new ArrayList<>();
    private List<Exame>  exames  = new ArrayList<>();
    private List<Vacina> vacinas = new ArrayList<>();


    public Prontuario() {}

    public Prontuario(Integer id, Idosa idosa, String historicoInternacoes) {
        this.id = id;
        this.idosa = idosa;
        this.historicoInternacoes = historicoInternacoes;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Idosa getIdosa() {
        return idosa;
    }

    public void setIdosa(Idosa idosa) {
        this.idosa = idosa;
    }

    public String getHistoricoInternacoes() {
        return historicoInternacoes;
    }

    public void setHistoricoInternacoes(String historicoInternacoes) {
        this.historicoInternacoes = historicoInternacoes;
    }

    public List<Consulta> getConsultas() {
        return consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public List<Prescricao> getPrescricoes() {
        return prescricoes;
    }

    public void setPrescricoes(List<Prescricao> prescricoes) {
        this.prescricoes = prescricoes;
    }

    public List<Exame> getExames() {
        return exames;
    }

    public void setExames(List<Exame> exames) {
        this.exames = exames;
    }

    public List<Vacina> getVacinas() {
        return vacinas;
    }

    public void setVacinas(List<Vacina> vacinas) {
        this.vacinas = vacinas;
    }

    public void adicionarConsulta(Consulta consulta) {
        if (consulta != null) {
            this.consultas.add(consulta);
        }
    }

    public void vincularResultadoExame(int exameId,
                                       LocalDate dataResultado,
                                       String resultado) {
        this.exames.stream()
                .filter(e -> e.getId() != null && e.getId() == exameId)
                .findFirst()
                .ifPresent(e -> e.vincularResultado(dataResultado, resultado));
    }


    public List<Consulta> buscarConsultasPorData(LocalDate inicio, LocalDate fim) {
        return consultas.stream()
                .filter(c -> c.getDataHora() != null)
                .filter(c -> {
                    LocalDate data = c.getDataHora().toLocalDate();
                    return !data.isBefore(inicio) && !data.isAfter(fim);
                })
                .collect(Collectors.toList());
    }


    public List<Consulta> buscarConsultasPorProfissional(int profissionalId) {
        return consultas.stream()
                .filter(c -> c.getProfissional() != null)
                .filter(c -> c.getProfissional().getId() == profissionalId)
                .collect(Collectors.toList());
    }

    //Gera resumo completo do histórico para relatórios.

    public String gerarResumoHistorico() {
        StringBuilder sb = new StringBuilder();

        // cabeçalho

        sb.append("       PRONTUÁRIO — RESUMO DO HISTÓRICO   \n");


        // dados da idosa
        if (idosa != null) {
            sb.append("Residente  : ").append(idosa.getNomeCompleto()).append("\n");
            sb.append("CPF        : ").append(idosa.getCpf()).append("\n");
            sb.append("Cartão SUS : ").append(
                    idosa.getCartaoSus() != null ? idosa.getCartaoSus() : "Não informado"
            ).append("\n");
            sb.append("Nascimento : ").append(idosa.getDataNascimento()).append("\n");
            sb.append("Entrada    : ").append(idosa.getDataEntrada()).append("\n");
        }

        sb.append("\n");

        // consultas
        sb.append("CONSULTAS (").append(consultas.size()).append(")\n");
        if (consultas.isEmpty()) {
            sb.append("  Nenhuma consulta registrada.\n");
        } else {
            consultas.forEach(c -> sb.append("  • ")
                    .append(c.getDataHora() != null ? c.getDataHora().toLocalDate() : "?")
                    .append(" — ").append(c.getTipo() != null ? c.getTipo().getLabel() : "?")
                    .append(" — ").append(c.getProfissional() != null
                            ? c.getProfissional().getNome() : "?")
                    .append("\n"));
        }

        sb.append("\n");

        // prescrições ativas hoje
        List<Prescricao> ativas = prescricoes.stream()
                .filter(Prescricao::isAtivaHoje)
                .collect(Collectors.toList());
        sb.append("MEDICAMENTOS ATIVOS (").append(ativas.size()).append(")\n");
        if (ativas.isEmpty()) {
            sb.append("  Nenhum medicamento ativo.\n");
        } else {
            ativas.forEach(p -> sb.append("  • ")
                    .append(p.getMedicamento())
                    .append(" — ").append(p.getDosagem() != null ? p.getDosagem() : "")
                    .append(" — ").append(p.getFrequencia() != null ? p.getFrequencia() : "")
                    .append("\n"));
        }

        sb.append("\n");

        // exames
        sb.append("EXAMES (").append(exames.size()).append(")\n");
        if (exames.isEmpty()) {
            sb.append("  Nenhum exame registrado.\n");
        } else {
            exames.forEach(e -> sb.append("  • ")
                    .append(e.getDescricao())
                    .append(" — ").append(e.getDataSolicitacao())
                    .append(" — ").append(e.getStatus())
                    .append("\n"));
        }

        sb.append("\n");

        // vacinas
        sb.append("VACINAS (").append(vacinas.size()).append(")\n");
        if (vacinas.isEmpty()) {
            sb.append("  Nenhuma vacina registrada.\n");
        } else {
            vacinas.forEach(v -> sb.append("  • ")
                    .append(v.getIdentificacao())
                    .append(" — ").append(v.getDataAplicacao())
                    .append("\n"));
        }

        sb.append("\n");

        // histórico de internações
        sb.append("HISTÓRICO DE INTERNAÇÕES\n");
        sb.append(historicoInternacoes != null
                && !historicoInternacoes.isBlank()
                ? "  " + historicoInternacoes
                : "  Nenhuma internação registrada.");
        sb.append("\n");

        return sb.toString();
    }
}