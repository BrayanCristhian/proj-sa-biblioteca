package com.biblioteca.repository;
import com.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LivroRepository extends JpaRepository<Livro, Long> {
    List<Livro> findByNomeContainingIgnoreCaseOrAutorContainingIgnoreCaseOrTemaContainingIgnoreCase(String nome, String autor, String tema);
}
