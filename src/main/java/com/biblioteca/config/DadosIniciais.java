package com.biblioteca.config;

import com.biblioteca.model.Livro;
import com.biblioteca.repository.LivroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DadosIniciais {
    @Bean
    CommandLineRunner inserirLivros(LivroRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                adicionar(repo, "Dom Casmurro", "Machado de Assis", "Romance");
                adicionar(repo, "O Pequeno Príncipe", "Antoine de Saint-Exupéry", "Infantil");
                adicionar(repo, "A Hora da Estrela", "Clarice Lispector", "Literatura brasileira");
                adicionar(repo, "1984", "George Orwell", "Ficção");
                adicionar(repo, "Capitães da Areia", "Jorge Amado", "Romance");
            }
        };
    }
    private void adicionar(LivroRepository repo, String nome, String autor, String tema) {
        Livro l = new Livro(); l.setNome(nome); l.setAutor(autor); l.setTema(tema); l.setDisponivel(true); repo.save(l);
    }
}
