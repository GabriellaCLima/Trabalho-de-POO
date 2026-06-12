package model;

import java.time.LocalDateTime;

public class Consulta {

    private Integer        id;
    private Idosa          idosa;
    private ProfissionalSaude profissional;
    private LocalDateTime  dataHora;
    private TipoConsulta   tipo;
    private String         motivo;
    private String         diagnosticoCid;
    private String         anotacoes;
    
    public Consulta() {}

    public Consulta(Integer id, Idosa idosa, ProfissionalSaude profissional,
                    LocalDateTime dataHora, TipoConsulta tipo,
                    String motivo, String diagnosticoCid, String anotacoes) {
        this.id              = id;
        this.idosa           = idosa;
        this.profissional    = profissional;
        this.dataHora        = dataHora;
        this.tipo            = tipo;
        this.motivo          = motivo;
        this.diagnosticoCid  = diagnosticoCid;
        this.anotacoes       = anotacoes;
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

    public ProfissionalSaude getProfissional() {
        return profissional;
    }

    public void setProfissional(ProfissionalSaude profissional) {
        this.profissional = profissional;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public TipoConsulta getTipo() {
        return tipo;
    }

    public void setTipo(TipoConsulta tipo) {
        this.tipo = tipo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDiagnosticoCid() {
        return diagnosticoCid;
    }

    public void setDiagnosticoCid(String diagnosticoCid) {
        this.diagnosticoCid = diagnosticoCid;
    }

    public String getAnotacoes() {
        return anotacoes;
    }

    public void setAnotacoes(String anotacoes) {
        this.anotacoes = anotacoes;
    }


    public void registrarDiagnostico(String cid) {
        this.diagnosticoCid = cid;
    }


    public String gerarEncaminhamento(String destino) {
        return "ENCAMINHAMENTO\n" +
                "==============\n" +
                "Paciente   : " + (idosa != null ? idosa.getNomeCompleto() : "-") + "\n" +
                "Data       : " + (dataHora != null ? dataHora.toLocalDate() : "-") + "\n" +
                "Profissional: " + (profissional != null ? profissional.getNome() : "-") + "\n" +
                "Destino    : " + destino + "\n" +
                "CID-10     : " + (diagnosticoCid != null ? diagnosticoCid : "Não informado") + "\n" +
                "Observações: " + (anotacoes != null ? anotacoes : "");
    }

    @Override
    public String toString() {
        return (dataHora != null ? dataHora.toLocalDate() : "?")
                + " — " + (tipo != null ? tipo.getLabel() : "?")
                + " — " + (profissional != null ? profissional.getNome() : "?");
    }
}