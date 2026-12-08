package com.biblioteca.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Entidade Empréstimo (TB_SB_EMPRESTIMO). */
public class Emprestimo {
    private Integer idEmprestimo;
    private Integer idLivro;
    private Integer idLeitor;
    private String tituloLivro; // apenas para exibição (JOIN)
    private String nomeLeitor;  // apenas para exibição (JOIN)
    private LocalDate dtEmprestimo;
    private LocalDate dtPrevisaoDevolucao;
    private LocalDate dtDevolucao;
    private boolean devolvido;

    public Integer getIdEmprestimo() { return idEmprestimo; }
    public void setIdEmprestimo(Integer id) { this.idEmprestimo = id; }
    public Integer getIdLivro() { return idLivro; }
    public void setIdLivro(Integer idLivro) { this.idLivro = idLivro; }
    public Integer getIdLeitor() { return idLeitor; }
    public void setIdLeitor(Integer idLeitor) { this.idLeitor = idLeitor; }
    public String getTituloLivro() { return tituloLivro; }
    public void setTituloLivro(String tituloLivro) { this.tituloLivro = tituloLivro; }
    public String getNomeLeitor() { return nomeLeitor; }
    public void setNomeLeitor(String nomeLeitor) { this.nomeLeitor = nomeLeitor; }
    public LocalDate getDtEmprestimo() { return dtEmprestimo; }
    public void setDtEmprestimo(LocalDate d) { this.dtEmprestimo = d; }
    public LocalDate getDtPrevisaoDevolucao() { return dtPrevisaoDevolucao; }
    public void setDtPrevisaoDevolucao(LocalDate d) { this.dtPrevisaoDevolucao = d; }
    public LocalDate getDtDevolucao() { return dtDevolucao; }
    public void setDtDevolucao(LocalDate d) { this.dtDevolucao = d; }
    public boolean isDevolvido() { return devolvido; }
    public void setDevolvido(boolean devolvido) { this.devolvido = devolvido; }

    /** Empréstimo em atraso: não devolvido e com a data prevista já vencida (RNF02). */
    public boolean isAtrasado() {
        return !devolvido && dtPrevisaoDevolucao.isBefore(LocalDate.now());
    }

    public long diasDeAtraso() {
        return isAtrasado() ? ChronoUnit.DAYS.between(dtPrevisaoDevolucao, LocalDate.now()) : 0;
    }
}
