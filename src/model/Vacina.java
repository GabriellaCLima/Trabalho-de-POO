package model;

import java.time.LocalDate;

public class Vacina {

    private Integer   id;
    private Idosa     idosa;
    private String    identificacao;
    private LocalDate dataAplicacao;

    public Vacina() {}

    public Vacina(Integer id, Idosa idosa, String identificacao, LocalDate dataAplicacao) {
        this.id            = id;
        this.idosa         = idosa;
        this.identificacao = identificacao;
        this.dataAplicacao = dataAplicacao;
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

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = identificacao;
    }

    public LocalDate getDataAplicacao() {
        return dataAplicacao;
    }

    public void setDataAplicacao(LocalDate dataAplicacao) {
        this.dataAplicacao = dataAplicacao;
    }


    @Override
    public String toString() {
        return identificacao + " — " + dataAplicacao;
    }
}