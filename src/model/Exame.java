package model;

import java.time.LocalDate;

public class Exame {

    private Integer id;
    private Idosa idosa;
    private String descricao;
    private LocalDate dataSolicitacao;
    private LocalDate dataResultado;
    private String  resultado;


    public Exame() {}

    public Exame(Integer id, Idosa idosa, String descricao, LocalDate dataSolicitacao, LocalDate dataResultado, String resultado) {
        this.id = id;
        this.idosa = idosa;
        this.descricao = descricao;
        this.dataSolicitacao = dataSolicitacao;
        this.dataResultado = dataResultado;
        this.resultado = resultado;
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDate dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public LocalDate getDataResultado() {
        return dataResultado;
    }

    public void setDataResultado(LocalDate dataResultado) {
        this.dataResultado = dataResultado;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }


    //Verifica se o exame já tem resultado vinculado.

    public boolean temResultado() {
        return dataResultado != null && resultado != null && !resultado.isBlank();
    }

    //Vincula o resultado ao exame.

    public void vincularResultado(LocalDate dataResultado, String resultado) {
        this.dataResultado = dataResultado;
        this.resultado     = resultado;
    }

    //Retorna o status do exame para exibição na tela.
    public String getStatus() {
        return temResultado() ? "✅ Com resultado" : "⏳ Aguardando resultado";
    }
    
    @Override
    public String toString() {
        return descricao + " — " + dataSolicitacao + " — " + getStatus();
    }
}