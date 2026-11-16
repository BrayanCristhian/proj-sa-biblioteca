package com.biblioteca.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reservas")
public class Reserva {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) private Usuario usuario;
    @ManyToOne(optional = false) private Livro livro;
    private LocalDate dataReserva = LocalDate.now();
    private String status = "ATIVA";

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Livro getLivro() { return livro; }
    public void setLivro(Livro livro) { this.livro = livro; }
    public LocalDate getDataReserva() { return dataReserva; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
