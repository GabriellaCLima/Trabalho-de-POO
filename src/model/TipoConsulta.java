package model;

public enum TipoConsulta {

    ROTINA("Rotina"),
    EMERGENCIA("Emergência"),
    ESPECIALIZADA("Especializada");

    private final String label;

    TipoConsulta(String label) {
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