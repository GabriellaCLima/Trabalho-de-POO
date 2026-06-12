package model;

import java.time.LocalDate;

public class Prescricao {

    private Integer id;
    private Idosa idosa;
    private String medicamento;
    private String dosagem;
    private String frequencia;
    private LocalDate dataInicio;
    private LocalDate dataFim;      // null = uso contínuo

    public Prescricao() {}

    public Prescricao(Integer id, Idosa idosa, String medicamento, String dosagem, String frequencia, LocalDate dataInicio, LocalDate dataFim) {
        this.id = id;
        this.idosa = idosa;
        this.medicamento = medicamento;
        this.dosagem = dosagem;
        this.frequencia = frequencia;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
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

    public String getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(String medicamento) {
        this.medicamento = medicamento;
    }

    public String getDosagem() {
        return dosagem;
    }

    public void setDosagem(String dosagem) {
        this.dosagem = dosagem;
    }

    public String getFrequencia() {
        return frequencia;
    }

    public void setFrequencia(String frequencia) {
        this.frequencia = frequencia;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    // Verifica se a prescrição está ativa em uma data específica

    public boolean isAtiva(LocalDate data) {
        if (data == null) return false;
        boolean aposInicio = !data.isBefore(dataInicio);
        boolean antesDoFim = (dataFim == null) || !data.isAfter(dataFim);
        return aposInicio && antesDoFim;
    }

    public boolean isAtivaHoje() {
        return isAtiva(LocalDate.now());
    }

    @Override
    public String toString() {
        String fim = (dataFim != null) ? dataFim.toString() : "uso contínuo";
        return medicamento
                + " — " + (dosagem != null ? dosagem : "")
                + " — " + (frequencia != null ? frequencia : "")
                + " (" + dataInicio + " até " + fim + ")";
    }
}