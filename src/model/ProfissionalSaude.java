package model;

public class ProfissionalSaude {

    private Integer id;
    private String  nome;
    private String  especialidade;
    private String  registro;


    public ProfissionalSaude() {}

    public ProfissionalSaude(Integer id, String nome,
                             String especialidade, String registro) {
        this.id            = id;
        this.nome          = nome;
        this.especialidade = especialidade;
        this.registro      = registro;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public String getRegistro() {
        return registro;
    }

    public void setRegistro(String registro) {
        this.registro = registro;
    }


    @Override
    public String toString() {
        if (especialidade != null && !especialidade.isBlank()) {
            return nome + " (" + especialidade + ")";
        }
        return nome;
    }
}