package model;

import java.time.LocalDate;

public class EventoSentinela {
    private Integer id;
    private Idosa idosa;
    private EventoSentinelaTipo tipo;
    private LocalDate dataEvento;

    public EventoSentinela() {}

    public EventoSentinela(Integer id, Idosa idosa, EventoSentinelaTipo tipo, LocalDate dataEvento) {
        this.id = id;
        this.idosa = idosa;
        this.tipo = tipo;
        this.dataEvento = dataEvento;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Idosa getIdosa() { return idosa; }
    public void setIdosa(Idosa idosa) { this.idosa = idosa; }

    public EventoSentinelaTipo getTipo() { return tipo; }
    public void setTipo(EventoSentinelaTipo tipo) { this.tipo = tipo; }

    public LocalDate getDataEvento() { return dataEvento; }
    public void setDataEvento(LocalDate dataEvento) { this.dataEvento = dataEvento; }
}