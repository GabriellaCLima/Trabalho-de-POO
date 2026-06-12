package model;

import java.time.LocalDate;

public class Idosa {
    private Integer id;
    private String nomeCompleto;
    private String cpf;
    private LocalDate dataNascimento;
    private String nomeMae;
    private String cartaoSus;
    private LocalDate dataEntrada;

    public Idosa() {}

    public Idosa(Integer id, String nomeCompleto, String cpf, LocalDate dataNascimento,
                 String nomeMae, String cartaoSus, LocalDate dataEntrada) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.nomeMae = nomeMae;
        this.cartaoSus = cartaoSus;
        this.dataEntrada = dataEntrada;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }

    public String getNomeMae() { return nomeMae; }
    public void setNomeMae(String nomeMae) { this.nomeMae = nomeMae; }

    public String getCartaoSus() { return cartaoSus; }
    public void setCartaoSus(String cartaoSus) { this.cartaoSus = cartaoSus; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }
}