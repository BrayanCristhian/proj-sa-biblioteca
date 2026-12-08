package com.biblioteca.model;

/** Entidade Leitor (TB_SB_LEITOR). */
public class Leitor {
    private Integer idLeitor;
    private String nome;
    private String cpf;
    private String email;

    public Leitor() {}

    public Leitor(Integer idLeitor, String nome, String cpf, String email) {
        this.idLeitor = idLeitor;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
    }

    public Integer getIdLeitor() { return idLeitor; }
    public void setIdLeitor(Integer idLeitor) { this.idLeitor = idLeitor; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /** CPF no formato 000.000.000-00 para exibição. */
    public String getCpfFormatado() {
        return cpf != null && cpf.length() == 11
            ? cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9)
            : cpf;
    }
}
