package model;

public enum EventoSentinelaTipo {
    TENTATIVA_SUICIDIO("Tentativa de suicídio"),
    QUEDAS("Quedas"),
    DIARREIA("Diarreia"),
    ESCABIOSE("Escabiose"),
    DESIDRATACAO("Desidratação"),
    ULCERA_PRESSAO("Uĺcera por pressão"),
    DESNUTRICAO("Desnutrição"),
    OBITO("Óbito"),
    PRESSAO_ARTERIAL("Pressão arterial"),
    GLICEMIA("Glicemia"),
    TEMPERATURA("Temperatura");

    private final String label;

    EventoSentinelaTipo(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}