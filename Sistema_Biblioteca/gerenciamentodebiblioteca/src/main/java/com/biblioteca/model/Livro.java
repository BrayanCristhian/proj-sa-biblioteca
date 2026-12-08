package com.biblioteca.model;

/** Entidade Livro (TB_SB_LIVRO). */
public class Livro {
    private Integer idLivro;
    private Integer idAutor;
    private String nomeAutor; // apenas para exibição (vem do JOIN com autor)
    private String titulo;
    private String isbn;
    private Integer anoPublicacao;
    private Integer exemplaresDisponiveis;

    public Livro() {}

    public Livro(Integer idLivro, Integer idAutor, String nomeAutor, String titulo, String isbn,
                 Integer anoPublicacao, Integer exemplaresDisponiveis) {
        this.idLivro = idLivro;
        this.idAutor = idAutor;
        this.nomeAutor = nomeAutor;
        this.titulo = titulo;
        this.isbn = isbn;
        this.anoPublicacao = anoPublicacao;
        this.exemplaresDisponiveis = exemplaresDisponiveis;
    }

    public Integer getIdLivro() { return idLivro; }
    public void setIdLivro(Integer idLivro) { this.idLivro = idLivro; }
    public Integer getIdAutor() { return idAutor; }
    public void setIdAutor(Integer idAutor) { this.idAutor = idAutor; }
    public String getNomeAutor() { return nomeAutor; }
    public void setNomeAutor(String nomeAutor) { this.nomeAutor = nomeAutor; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(Integer anoPublicacao) { this.anoPublicacao = anoPublicacao; }
    public Integer getExemplaresDisponiveis() { return exemplaresDisponiveis; }
    public void setExemplaresDisponiveis(Integer e) { this.exemplaresDisponiveis = e; }
}
