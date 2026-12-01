package com.biblioteca.model;

/** Entidade Autor (TB_SB_AUTOR). */
public class Autor {
    private Integer idAutor;
    private String nome;
    private String nacionalidade;

    public Autor() {}

    public Autor(Integer idAutor, String nome, String nacionalidade) {
        this.idAutor = idAutor;
        this.nome = nome;
        this.nacionalidade = nacionalidade;
    }

    public Autor(String nome, String nacionalidade) {
        this(null, nome, nacionalidade);
    }

    public Integer getIdAutor() { return idAutor; }
    public void setIdAutor(Integer idAutor) { this.idAutor = idAutor; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getNacionalidade() { return nacionalidade; }
    public void setNacionalidade(String nacionalidade) { this.nacionalidade = nacionalidade; }

    /** Usado pelo JComboBox para exibir o nome do autor. */
    @Override
    public String toString() { return nome; }
}
